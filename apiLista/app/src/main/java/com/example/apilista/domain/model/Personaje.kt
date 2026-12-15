package com.example.apilista.domain.model

data class Personaje(
    val id: Int,
    val nombre: String,
    val especie: String,
    val estado: String,
    val imagen: String,
    val episodios: List<Episodio> = emptyList()
)