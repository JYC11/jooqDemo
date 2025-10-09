package org.example.jooqdemo.film

import org.example.jooqdemo.film.dto.FilmActorPage
import org.example.jooqdemo.film.dto.FilmWithActor
import org.example.jooqdemo.film.dto.PagedResponse
import org.example.jooqdemo.film.dto.SimpleFilmInfo
import org.jooq.Configuration
import org.jooq.DSLContext
import org.jooq.generated.tables.daos.JFilmDao
import org.jooq.generated.tables.pojos.JFilm
import org.jooq.generated.tables.references.ACTOR
import org.jooq.generated.tables.references.FILM
import org.jooq.generated.tables.references.FILM_ACTOR
import org.jooq.impl.DSL.concat
import org.jooq.impl.DSL.inline
import org.springframework.stereotype.Repository

@Repository
class FilmRepository(
    private val dslContext: DSLContext,
    configuration: Configuration
) {
    private val dao = JFilmDao(configuration)

    fun findById(id: Int): JFilm? {
        return dao.findById(id)
    }

    fun findByRangeBetween(start: Short, end: Short): List<JFilm> {
        return dao.fetchRangeOfLength(start, end)
    }

    fun findSimpleFilmInfoById(id: Int): SimpleFilmInfo? {
        return dslContext.select(
            FILM.FILM_ID,
            FILM.TITLE,
            FILM.DESCRIPTION,
        )
            .from(FILM)
            .where(FILM.FILM_ID.eq(id))
            .fetchOneInto(SimpleFilmInfo::class.java)
    }

    fun findFilmWithActors(page: Long, pageSize: Long): List<FilmWithActor> {
        return dslContext.select(
            FILM,
            FILM_ACTOR,
            ACTOR,
        ).from(FILM)
            .join(FILM_ACTOR)
            .on(FILM_ACTOR.FILM_ID.eq(FILM.FILM_ID))
            .join(ACTOR)
            .on(FILM_ACTOR.ACTOR_ID.eq(ACTOR.ACTOR_ID))
            .offset((page - 1) * pageSize)
            .limit(pageSize)
            .fetchInto(FilmWithActor::class.java)
    }

    fun paginateFilmWithActors(page: Long, pageSize: Long): PagedResponse<FilmActorPage> {
        val content = dslContext.select(
            FILM.TITLE,
            concat(ACTOR.FIRST_NAME, inline(" "), ACTOR.LAST_NAME).`as`("actorFullName"),
            FILM.FILM_ID
        ).from(FILM)
            .join(FILM_ACTOR)
            .on(FILM_ACTOR.FILM_ID.eq(FILM.FILM_ID))
            .join(ACTOR)
            .on(FILM_ACTOR.ACTOR_ID.eq(ACTOR.ACTOR_ID))
            .offset((page - 1) * pageSize)
            .limit(pageSize)
            .fetchInto(FilmActorPage::class.java)
        return PagedResponse(content, page, pageSize)
    }
}