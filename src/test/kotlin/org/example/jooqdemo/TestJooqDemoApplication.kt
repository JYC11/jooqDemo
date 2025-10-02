package org.example.jooqdemo

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
    fromApplication<JooqDemoApplication>().run(*args)
}
