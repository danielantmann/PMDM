package com.example.practicaapimusica.domain.model

data class Cancion(
    val id: Int = 0,
    val titulo: String = "",
    val banda: String = "",
    val anio: Int = 0,
    val genero: String = "",        // viene en GET como texto ("Grunge")
    val generoId: Int = 1,          // se envía en POST/PUT como número (1, 2, 3...)
    val propietarioId: Int = 0,
    val propietarioNombre: String = ""
)