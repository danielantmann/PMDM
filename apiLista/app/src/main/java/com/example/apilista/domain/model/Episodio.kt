package com.example.apilista.domain.model

data class Episodio(
    val id: Int,
    val titulo: String,
    val temporada: String,
    val visto: Boolean = false,
    val categoria: String = "Principal"
)