package org.example.jooqdemo.film.enums

import org.jooq.impl.EnumConverter

enum class PriceCategory {
    CHEAP,
    NORMAL,
    EXPENSIVE,
}

class PriceCategoryConverter : EnumConverter<String, PriceCategory>
    (
    String::class.java,
    PriceCategory::class.java,
    { enum: PriceCategory -> enum.name },
)