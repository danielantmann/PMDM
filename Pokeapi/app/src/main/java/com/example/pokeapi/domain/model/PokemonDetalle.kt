package com.example.pokeapi.domain.model

data class PokemonDetalle(
    val id: Int,
    val nombre: String,
    val imagenUrl: String,
    val tipos: List<Tipo>,
    val habilidades: List<Habilidad>,
    val stats: List<Stat>
)

data class Tipo(val nombre: String)
data class Habilidad(val nombre: String)
data class Stat(val nombre: String, val valor: Int)