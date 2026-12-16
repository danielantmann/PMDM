package com.example.pokeapi.ui.main

import com.example.pokeapi.domain.model.Pokemon
import com.example.pokeapi.domain.model.PokemonDetalle

data class MainState(
    val pokemons: List<Pokemon> = emptyList(),
    val seleccionadoId: Int? = null,
    val evoluciones: List<Pokemon> = emptyList(),
    val detalle: PokemonDetalle? = null,
    val textoBusqueda: String = "",
    val loading: Boolean = false,
    val error: String? = null
)