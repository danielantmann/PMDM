package com.example.redoexmancompose.domain.model

data class Persona(
    val id: Long = 0L,
    val nombre: String = "",
    val libros: List<Libro> = emptyList()
)
