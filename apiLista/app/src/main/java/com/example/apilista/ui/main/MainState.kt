package com.example.apilista.ui.main

import com.example.apilista.domain.model.Personaje

data class MainState(
    val personajes: List<Personaje> = emptyList(),
    val personaSeleccionadaId: Int? = null,
    val detalle: Personaje? = null,
    val idBuscar: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    val nombreNuevo: String = "",
    val especieNueva: String = "Human"
)