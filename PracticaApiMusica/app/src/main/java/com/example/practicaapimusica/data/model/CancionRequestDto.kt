package com.example.practicaapimusica.data.model

import com.example.practicaapimusica.domain.model.Cancion

data class CancionRequestDto(
    val titulo: String,
    val banda: String,
    val anio: Int,
    val generoId: Int
)

fun Cancion.toRequestDto() = CancionRequestDto(
    titulo = titulo,
    banda = banda,
    anio = anio,
    generoId = generoId
)