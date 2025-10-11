package org.example.jooqdemo.film.dto

import java.math.BigDecimal

data class FilmPriceSummary(
    val filmId: Int,
    val title: String,
    val rentalRate: BigDecimal,
    val priceCategory: String,
    val totalInventory: Int
)
