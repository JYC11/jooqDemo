package org.example.jooqdemo

import org.jooq.DSLContext
import org.jooq.generated.tables.Actor
import org.jooq.generated.tables.Actor.Companion.ACTOR
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@SpringBootTest
class JooqDemoApplicationTests {

    @Autowired
    private lateinit var dslContext: DSLContext

    @Test
    fun test() {
        dslContext.selectFrom(ACTOR)
            .limit(10)
            .fetch()
    }

}
