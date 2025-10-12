package org.example.jooqdemo

import java.time.LocalDateTime
import org.assertj.core.api.Assertions.assertThat
import org.example.jooqdemo.actor.ActorRepository
import org.example.jooqdemo.actor.dto.ActorFilmographySearchOption
import org.example.jooqdemo.actor.dto.ActorUpdateRequest
import org.example.jooqdemo.film.FilmRepository
import org.jooq.DSLContext
import org.jooq.generated.tables.pojos.JActor
import org.jooq.generated.tables.references.ACTOR
import org.jooq.impl.DSL.dual
import org.jooq.impl.DSL.field
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
class JooqDemoApplicationTests {

    @Autowired
    private lateinit var dslContext: DSLContext

    @Autowired
    private lateinit var filmRepository: FilmRepository

    @Autowired
    private lateinit var actorRepository: ActorRepository

    @BeforeEach
    @Transactional
    fun setup() {
        dslContext.deleteFrom(ACTOR)
            .where(ACTOR.FIRST_NAME.eq("TEST"))
            .execute()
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

        val films = filmRepository.findRentedFilmByTitle(filmTitle)

        assertThat(films).isNotEmpty()
    }

    @Test
    fun `should be able to insert with DAO`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
            lastUpdate = LocalDateTime.now()
        )
        val insertedActor = actorRepository.saveByDao(actor)
        assertThat(insertedActor.actorId).isNotNull()
    }

    @Test
    fun `should be able to insert by using active record`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
            lastUpdate = LocalDateTime.now()
        )
        val insertedActor = actorRepository.saveByActiveRecord(actor)
        assertThat(insertedActor.actorId).isNotNull()
        assertThat(actor.actorId).isNull()
    }

    @Test
    fun `should be able to insert and return pk`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
            lastUpdate = LocalDateTime.now()
        )
        val pk = filmRepository.saveAndReturnPk(actor)
        assertThat(pk).isNotNull()
    }

    @Test
    fun `should be able to insert and return row`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
        )
        val insertedActor = filmRepository.saveAndReturnRow(actor)
        assertThat(insertedActor).isNotNull()
        assertThat(insertedActor).hasNoNullFieldsOrProperties()
    }

    @Test
    fun `should be able to bulk insert`() {
        val actor1 = JActor(
            firstName = "TEST",
            lastName = "ONE",
        )
        val actor2 = JActor(
            firstName = "TEST",
            lastName = "TWO",
        )
        filmRepository.bulkInsert(listOf(actor1, actor2))
    }

    @Test
    @Transactional
    fun `should be able to update with dao`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
            lastUpdate = LocalDateTime.now()
        )
        val insertedActor = actorRepository.saveByDao(actor)

        insertedActor.firstName = "NEW NAME"
        actorRepository.updateByDao(insertedActor)

        val updatedActor = actorRepository.findById(insertedActor.actorId!!)
        assertThat(updatedActor).isNotNull()
        assertThat(updatedActor!!.firstName).isEqualTo("NEW NAME")
    }

    @Test
    @Transactional
    fun `should be able to update certain fields`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
            lastUpdate = LocalDateTime.now()
        )
        val pk = filmRepository.saveAndReturnPk(actor)

        val updateRequest = ActorUpdateRequest(
            firstName = "NEW NAME",
        )

        actorRepository.updateWithDto(pk, updateRequest)

        val updatedActor = actorRepository.findById(pk)
        assertThat(updatedActor).isNotNull()
        assertThat(updatedActor!!.firstName).isEqualTo("NEW NAME")
    }

    @Test
    @Transactional
    fun `should be able to update certain fields with active record`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
            lastUpdate = LocalDateTime.now()
        )
        val pk = filmRepository.saveAndReturnPk(actor)

        val updateRequest = ActorUpdateRequest(
            firstName = "NEW NAME",
        )

        actorRepository.updateWithActiveRecord(pk, updateRequest)

        val updatedActor = actorRepository.findById(pk)
        assertThat(updatedActor).isNotNull()
        assertThat(updatedActor!!.firstName).isEqualTo("NEW NAME")
    }

    @Test
    @Transactional
    fun `should be able to delete with dao`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
            lastUpdate = LocalDateTime.now()
        )
        val pk = filmRepository.saveAndReturnPk(actor)

        actorRepository.deleteByIdDao(pk)

        val deletedActor = actorRepository.findById(pk)
        assertThat(deletedActor).isNull()
    }

    @Test
    @Transactional
    fun `should be able to delete with query`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
            lastUpdate = LocalDateTime.now()
        )
        val pk = filmRepository.saveAndReturnPk(actor)

        actorRepository.deleteById(pk)

        val deletedActor = actorRepository.findById(pk)
        assertThat(deletedActor).isNull()
    }

    @Test
    @Transactional
    fun `should be able to delete with active record`() {
        val actor = JActor(
            firstName = "TEST",
            lastName = "ACTOR",
            lastUpdate = LocalDateTime.now()
        )
        val pk = filmRepository.saveAndReturnPk(actor)

        actorRepository.deleteByActiveRecord(pk)
        val deletedActor = actorRepository.findById(pk)
        assertThat(deletedActor).isNull()
    }

    @Test
    fun `should be able to query activeRecord`() {
        val id = 1
        val actorRecord = actorRepository.findActorRecordById(id)
        assertThat(actorRecord).isNotNull()
        assertThat(actorRecord).hasNoNullFieldsOrProperties()
    }

    @Test
    fun `should be able to refresh active record`() {
        val id = 1
        val actorRecord = actorRepository.findActorRecordById(id)
        assertThat(actorRecord).isNotNull()
        actorRecord?.firstName = null
        actorRecord?.refresh()
        assertThat(actorRecord?.firstName).isNotNull()
    }

    @Test
    @Transactional
    fun `should be able to insert with active record directly`() {
        val actorRecord = dslContext.newRecord(ACTOR)
        actorRecord.firstName = "TEST"
        actorRecord.lastName = "ACTOR"
        actorRecord.insert()
        actorRecord.refresh()
        assertThat(actorRecord).hasNoNullFieldsOrProperties()
    }

    @Test
    @Transactional
    fun `should be able to update with active record directly`() {
        val actorRecord = dslContext.newRecord(ACTOR)
        actorRecord.firstName = "TEST"
        actorRecord.lastName = "ACTOR"
        actorRecord.insert()
        actorRecord.refresh()

        actorRecord.firstName = "NEW NAME"
        actorRecord.update()
        actorRecord.refresh()

        assertThat(actorRecord.firstName).isEqualTo("NEW NAME")
    }

    @Test
    @Transactional
    fun `should be able to delete with active record directly`() {
        val actorRecord = dslContext.newRecord(ACTOR)
        actorRecord.firstName = "TEST"
        actorRecord.lastName = "ACTOR"
        actorRecord.insert()
        actorRecord.refresh()
        val actorId = actorRecord.actorId

        actorRecord.delete()
        val deletedActor = actorRepository.findById(actorId)
        assertThat(deletedActor).isNull()
    }

    // doesn't work??
//    @Test
//    fun `slow query test`() {
//        dslContext.select(field("pg_sleep(4)"))
//            .from(dual())
//            .execute()
//    }
}

