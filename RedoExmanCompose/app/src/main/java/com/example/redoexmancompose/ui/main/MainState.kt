package com.example.redoexmancompose.ui.main

import com.example.redoexmancompose.domain.model.Libro
import com.example.redoexmancompose.domain.model.Persona

data class MainState(
    val personas: List<Persona> = emptyList(),
    val personaSeleccionadaId: Long? = null,
    val libroSeleccionadoId: Long? = null,
    val nuevoLibro: Libro = Libro(),
    val error: String? = null,
    val mensaje: String? = null
)