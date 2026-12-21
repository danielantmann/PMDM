package com.example.practicaapimusica.data.model

import com.example.practicaapimusica.domain.model.Cancion

data class CancionResponseDto(
    val id: Int = 0,
    val titulo: String = "",
    val banda: String = "",
    val anio: Int = 0,
    val genero: String = "",
    val propietarioId: Int = 0,
    val propietarioNombre: String = ""
) {
    fun toDomain() = Cancion(
        id = id,
        titulo = titulo,
        banda = banda,
        anio = anio,
        genero = genero,
        generoId = 1, // el GET no trae generoId; por defecto 1 y editable en el formulario
        propietarioId = propietarioId,
        propietarioNombre = propietarioNombre
    )
}