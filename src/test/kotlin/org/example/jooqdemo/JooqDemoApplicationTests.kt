package org.example.jooqdemo

import org.assertj.core.api.Assertions.assertThat
import org.example.jooqdemo.actor.ActorRepository
import org.example.jooqdemo.actor.dto.ActorFilmographySearchOption
import org.example.jooqdemo.film.FilmRepository
import org.jooq.DSLContext
import org.jooq.generated.tables.JActor.Companion.ACTOR
import org.jooq.generated.tables.pojos.JFilm
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class JooqDemoApplicationTests {

    @Autowired
    private lateinit var dslContext: DSLContext

    @Autowired
    private lateinit var filmRepository: FilmRepository

    @Autowired
    private lateinit var actorRepository: ActorRepository

    @Test
    fun `DSLContext should work`() {
        dslContext.selectFrom(ACTOR)
            .limit(10)
            .fetch()
    }

    @Test
    fun `should be able to query film by id`() {
        val film = filmRepository.findById(1)
        assertThat(film).isNotNull()
    }

    @Test
    fun `should be able to query film by id into dto`() {
        val film = filmRepository.findSimpleFilmInfoById(1)
        assertThat(film).isNotNull()
    }

    @Test
    fun `should be able to query film with actors`() {
        val filmWithActors = filmRepository.findFilmWithActors(1, 10)
        assertThat(filmWithActors).isNotEmpty()
    }

    @Test
    fun `should be able to paginate film with actors`() {
        val page = 1L
        val pageSize = 10L
        val filmPage = filmRepository.paginateFilmWithActors(page, pageSize)
        assertThat(filmPage.items).isNotEmpty()
        assertThat(filmPage.page).isEqualTo(page)
        assertThat(filmPage.pageSize).isEqualTo(pageSize)
    }

    @Test
    fun `should be able to query films by range`() {
        val films = filmRepository.findByRangeBetween(100, 110)
        assertThat(films).isNotEmpty()
        films.forEach {
            assertThat(it.length).isBetween(100, 110)
        }
    }

    @Test
    fun `should be able to query with AND condition`() {
        val firstName = "ED"
        val lastName = "CHASE"

        val actors = actorRepository.findByFirstNameAndLastName(firstName, lastName)

        assertThat(actors).hasSize(1)
    }

    @Test
    fun `should be able to query with OR condition`() {
        val firstName = "ED"
        val lastName = "CHASE"

        val actors = actorRepository.findByFirstNameOrLastName(firstName, lastName)

        assertThat(actors).hasSizeGreaterThanOrEqualTo(1)
    }

    @Test
    fun `should be able to query with IN condition`() {
        val actors = actorRepository.findByIdIn(listOf(1, 2, 3))

        assertThat(actors).hasSize(3)
    }

    @Test
    fun `should be able to query with many conditions`() {
        val searchOption1 = ActorFilmographySearchOption(
            actorName = "LOLLOBRIGIDA"
        )

        val filmography1 = actorRepository.findActorFilmography(searchOption1)

        assertThat(filmography1).hasSize(1)
        assertThat(filmography1.first().films).hasSizeGreaterThanOrEqualTo(1)

        val searchOption2 = ActorFilmographySearchOption(
            actorName = "LOLLOBRIGIDA",
            filmTitle = "COMMANDMENTS EXPRESS"
        )

        val filmography2 = actorRepository.findActorFilmography(searchOption2)

        assertThat(filmography2).hasSize(1)
        assertThat(filmography2.first().films).hasSize(1)
    }

    @Test
    fun `should be able to query with scalar subquery`() {
        val filmTitle = "EGG"

        val priceSummaryList = filmRepository.findFilmPriceSummaryByFilmTitle(filmTitle)

        assertThat(priceSummaryList).isNotEmpty()
    }

    @Test
    fun `should be able to query with inline view`() {
        val filmTitle = "EGG"

        val rentalSummaryList = filmRepository.findFilmRentalSummaryByFilmTitle(filmTitle)

        assertThat(rentalSummaryList).isNotEmpty()
    }

    @Test
    fun `should be able to conditionally subquery`() {
        val filmTitle = "EGG"

        val films: List<JFilm> = filmRepository.findRentedFilmByTitle(filmTitle)

        assertThat(films).isNotEmpty()
    }
}

