package com.example.redoexmancompose.domain.model

data class Libro(
    val id: Long = 0L,
    val titulo: String = "",
    val autor: String = "",
    val isLeido: Boolean = false,
    val genero: String = "Fantasía"
)
