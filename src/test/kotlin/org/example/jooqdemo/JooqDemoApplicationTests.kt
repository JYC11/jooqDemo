package org.example.jooqdemo

import org.assertj.core.api.Assertions.assertThat
import org.example.jooqdemo.film.FilmRepository
import org.jooq.DSLContext
import org.jooq.generated.tables.JActor.Companion.ACTOR
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class JooqDemoApplicationTests {

    @Autowired
    private lateinit var dslContext: DSLContext

    @Autowired
    private lateinit var filmRepository: FilmRepository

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
}
