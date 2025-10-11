package org.example.jooqdemo.film.dto

import java.math.BigDecimal

data class FilmRentalSummary(
    val filmId: Int,
    val title: String,
    val averageRentalDuration: BigDecimal,
)
