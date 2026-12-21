package com.example.practicaapimusica.data.model

import com.example.practicaapimusica.domain.model.Genero

data class GeneroDto(
    val id: Int = 0,
    val nombre: String = ""
) {
    fun toDomain() = Genero(id, nombre)
}