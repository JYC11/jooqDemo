package org.example.jooqdemo.film.dto

import org.jooq.generated.tables.pojos.JActor
import org.jooq.generated.tables.pojos.JFilm
import org.jooq.generated.tables.pojos.JFilmActor

data class FilmWithActor(
    val film: JFilm,
    val filmActor: JFilmActor,
    val actor: JActor,
)
