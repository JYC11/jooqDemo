package org.example.jooqdemo.dto

data class PagedResponse<T>(
    val items: List<T>,
    val page: Long,
    val pageSize: Long,
)
