package org.example.jooqdemo.film.dto

import java.math.BigDecimal
import org.example.jooqdemo.film.enums.PriceCategory

data class FilmPriceSummary(
    val filmId: Int,
    val title: String,
    val rentalRate: BigDecimal,
    val priceCategory: PriceCategory,
    val totalInventory: Int
)
