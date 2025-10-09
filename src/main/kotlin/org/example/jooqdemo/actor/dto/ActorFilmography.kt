package org.example.jooqdemo.actor.dto

import org.jooq.generated.tables.pojos.JActor
import org.jooq.generated.tables.pojos.JFilm

data class ActorFilmography(
    val actor: JActor,
    val films: List<JFilm>
)
