package org.example.jooqdemo.film

import java.math.BigDecimal
import org.example.jooqdemo.film.dto.FilmActorPage
import org.example.jooqdemo.film.dto.FilmPriceSummary
import org.example.jooqdemo.film.dto.FilmRentalSummary
import org.example.jooqdemo.film.dto.FilmWithActor
import org.example.jooqdemo.film.dto.PagedResponse
import org.example.jooqdemo.film.dto.SimpleFilmInfo
import org.example.jooqdemo.film.enums.PriceCategoryConverter
import org.jooq.Configuration
import org.jooq.DSLContext
import org.jooq.DatePart
import org.jooq.generated.tables.daos.JFilmDao
import org.jooq.generated.tables.pojos.JActor
import org.jooq.generated.tables.pojos.JFilm
import org.jooq.generated.tables.references.ACTOR
import org.jooq.generated.tables.references.FILM
import org.jooq.generated.tables.references.FILM_ACTOR
import org.jooq.generated.tables.references.INVENTORY
import org.jooq.generated.tables.references.RENTAL
import org.jooq.impl.DSL.avg
import org.jooq.impl.DSL.concat
import org.jooq.impl.DSL.field
import org.jooq.impl.DSL.inline
import org.jooq.impl.DSL.localDateTimeDiff
import org.jooq.impl.DSL.name
import org.jooq.impl.DSL.row
import org.jooq.impl.DSL.select
import org.jooq.impl.DSL.selectCount
import org.jooq.impl.DSL.selectOne
import org.jooq.impl.DSL.`when`
import org.jooq.kotlin.`as`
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

    fun findFilmPriceSummaryByFilmTitle(filmTitle: String): List<FilmPriceSummary> {
        return dslContext.select(
            FILM.FILM_ID,
            FILM.TITLE,
            FILM.RENTAL_RATE,
            `when`(FILM.RENTAL_RATE.le(BigDecimal.valueOf(1.0)), "CHEAP")
                .`when`(FILM.RENTAL_RATE.le(BigDecimal.valueOf(3.0)), "NORMAL")
                .otherwise("EXPENSIVE")
                .`as`("price_category").convert(PriceCategoryConverter()),
            selectCount().from(INVENTORY).where(
                INVENTORY.FILM_ID.eq(FILM.FILM_ID)
            ).`as`("total_inventory")
        ).from(FILM)
            .where(FILM.TITLE.containsIgnoreCase(filmTitle))
            .fetchInto(FilmPriceSummary::class.java)
    }

    fun findFilmRentalSummaryByFilmTitle(filmTitle: String): List<FilmRentalSummary> {
        val rentalDurationInfoSubquery = select(
            INVENTORY.FILM_ID,
            avg(
                localDateTimeDiff(
                    DatePart.DAY,
                    RENTAL.RENTAL_DATE,
                    RENTAL.RETURN_DATE,
                )
            ).`as`("average_rental_duration")
        ).from(RENTAL)
            .join(INVENTORY).on(RENTAL.INVENTORY_ID.eq(INVENTORY.INVENTORY_ID))
            .where(RENTAL.RETURN_DATE.isNotNull())
            .groupBy(INVENTORY.FILM_ID)
            .asTable("rental_duration_info")
        return dslContext.select(
            FILM.FILM_ID,
            FILM.TITLE,
            rentalDurationInfoSubquery.field("average_rental_duration", BigDecimal::class.java)
        ).from(FILM)
            .join(rentalDurationInfoSubquery)
            .on(FILM.FILM_ID.eq(rentalDurationInfoSubquery.field(INVENTORY.FILM_ID)))
            .where(FILM.TITLE.containsIgnoreCase(filmTitle))
            .orderBy(field(name("average_rental_duration")))
            .fetchInto(FilmRentalSummary::class.java)
    }

    fun findRentedFilmByTitle(filmTitle: String): List<JFilm> {
        return dslContext.selectFrom(FILM)
            .whereExists(
                selectOne()
                    .from(INVENTORY)
                    .join(RENTAL).on(RENTAL.INVENTORY_ID.eq(INVENTORY.INVENTORY_ID))
                    .where(
                        FILM.FILM_ID.eq(INVENTORY.FILM_ID)
                    )
            ).and(FILM.TITLE.containsIgnoreCase(filmTitle))
            .fetchInto(JFilm::class.java)
    }

    fun saveAndReturnPk(actor: JActor): Int? {
        return dslContext.insertInto(
            ACTOR,
            ACTOR.FIRST_NAME,
            ACTOR.LAST_NAME,
            ).values(
                actor.firstName,
                actor.lastName,
            ).returningResult(ACTOR.ACTOR_ID)
            .fetchOneInto(Int::class.java)
    }

    fun saveAndReturnRow(actor: JActor): JActor? {
        return dslContext.insertInto(
            ACTOR,
            ACTOR.FIRST_NAME,
            ACTOR.LAST_NAME,
        ).values(
            actor.firstName,
            actor.lastName,
        ).returningResult(ACTOR.fields().toList())
            .fetchOneInto(JActor::class.java)
    }

    fun bulkInsert(actors: List<JActor>) {
        dslContext.insertInto(ACTOR, ACTOR.FIRST_NAME, ACTOR.LAST_NAME)
            .valuesOfRows(actors.map { row(it.firstName, it.lastName) })
            .execute()
    }
}