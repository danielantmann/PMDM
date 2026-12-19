package com.example.practicaexdocker.data.model

import com.example.practicaexdocker.domain.model.Cosa

data class CosaDto(
    val id: Int = 0,
    val userId: Int = 0,
    val nombre: String = "",
    val descripcion: String = ""
) {
    fun toDomain() = Cosa(id, userId, nombre, descripcion)
}

fun Cosa.toDto() = CosaDto(id, userId, nombre, descripcion)