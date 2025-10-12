package org.example.jooqdemo.config

import org.jooq.ExecuteContext
import org.jooq.ExecuteListener
import org.jooq.Query
import org.jooq.tools.StopWatch
import org.slf4j.LoggerFactory
import java.time.Duration

class PerformanceListener : ExecuteListener {

    private var watch: StopWatch? = null
    private companion object {
        val SLOW_QUERY_LIMIT: Duration = Duration.ofSeconds(3)
        private val log = LoggerFactory.getLogger(PerformanceListener::class.java)
    }

    override fun executeStart(ctx: ExecuteContext) {
        watch = StopWatch()
    }

    override fun executeEnd(ctx: ExecuteContext) {
        val queryTimeNano = watch!!.split()

        if (queryTimeNano > SLOW_QUERY_LIMIT.toNanos()) {
            val query: Query? = ctx.query()
            val executeTime = Duration.ofNanos(queryTimeNano)
            log.warn(
                """
                ### Slow SQL 탐지 >>
                경고: jOOQ로 실행된 쿼리 중 ${SLOW_QUERY_LIMIT.seconds}초 이상 실행된 쿼리가 있습니다.
                실행시간: ${millisToSeconds(executeTime)}초
                실행쿼리: $query
                """.trimIndent()
            )
        }
    }

    private fun millisToSeconds(duration: Duration): String {
        return "%.1f".format(duration.toMillis() / 1000.0)
    }
}