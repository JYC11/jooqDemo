package org.example.jooqdemo.film.dto

data class PagedResponse<T>(
    val items: List<T>,
    val page: Long,
    val pageSize: Long,
)
