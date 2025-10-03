package org.example.jooqdemo.film

import org.springframework.stereotype.Service

@Service
class FilmService(
    private val filmRepository: FilmRepository
) {

    fun getFilmActorPage(page: Long, pageSize: Long) {
        filmRepository.findFilmWithActors(page, pageSize)
    }
}