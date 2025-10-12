package org.example.jooqdemo.actor

import org.example.jooqdemo.actor.dto.ActorFilmography
import org.example.jooqdemo.actor.dto.ActorFilmographySearchOption
import org.example.jooqdemo.utils.containsIfNotBlank
import org.example.jooqdemo.utils.emptyIn
import org.jooq.Configuration
import org.jooq.DSLContext
import org.jooq.generated.tables.daos.JActorDao
import org.jooq.generated.tables.pojos.JActor
import org.jooq.generated.tables.pojos.JFilm
import org.jooq.generated.tables.records.JActorRecord
import org.jooq.generated.tables.references.ACTOR
import org.jooq.generated.tables.references.FILM
import org.jooq.generated.tables.references.FILM_ACTOR
import org.springframework.stereotype.Repository

@Repository
class ActorRepository(
    private val dslContext: DSLContext,
    configuration: Configuration
) {
    private val dao = JActorDao(configuration)

    fun findByFirstNameAndLastName(firstName: String, lastName: String): List<JActor> {
        return dslContext.selectFrom(ACTOR)
            .where(ACTOR.FIRST_NAME.eq(firstName).and(ACTOR.LAST_NAME.eq(lastName)))
            .fetchInto(JActor::class.java)
    }

    fun findByFirstNameOrLastName(firstName: String, lastName: String): List<JActor> {
        return dslContext.selectFrom(ACTOR)
            .where(ACTOR.FIRST_NAME.eq(firstName).or(ACTOR.LAST_NAME.eq(lastName)))
            .fetchInto(JActor::class.java)
    }

    fun findByIdIn(ids: List<Int>): List<JActor> {
        return dslContext.selectFrom(ACTOR)
            .where(ACTOR.ACTOR_ID.emptyIn(ids))
            .fetchInto(JActor::class.java)
    }

    fun findActorFilmography(searchOption: ActorFilmographySearchOption): List<ActorFilmography> {
        val actorListMap = dslContext.select(
            ACTOR.`as`("actor"),
            FILM.`as`("film"),
        ).from(ACTOR)
            .join(FILM_ACTOR).on(FILM_ACTOR.ACTOR_ID.eq(ACTOR.ACTOR_ID))
            .join(FILM).on(FILM_ACTOR.FILM_ID.eq(FILM.FILM_ID))
            .where(
                ACTOR.FIRST_NAME.concat(" ").concat(ACTOR.LAST_NAME).containsIfNotBlank(searchOption.actorName),
                FILM.TITLE.containsIfNotBlank(searchOption.filmTitle)
            )
            .fetchGroups(
                { record -> record.get("actor", JActor::class.java) },
                { record -> record.get("film", JFilm::class.java) }
            )

        return actorListMap.map { (actor, films) ->
            ActorFilmography(actor, films)
        }
    }

    fun saveByDao(actor: JActor): JActor {
        dao.insert(actor)
        return actor
    }

    fun saveByActiveRecord(actor: JActor): JActorRecord {
        val actorRecord = dslContext.newRecord(ACTOR, actor)
        actorRecord.insert()
        return actorRecord
    }


}