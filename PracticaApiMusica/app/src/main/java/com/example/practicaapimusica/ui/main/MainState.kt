package com.example.practicaapimusica.ui.main

import com.example.practicaapimusica.domain.model.Cancion
import com.example.practicaapimusica.domain.model.Usuario

data class LoginFormState(
    val name: String = "",
    val password: String = "",
    val email: String = "",     // reservado para registro futuro
    val nombre: String = ""     // reservado para registro futuro
)

data class MainState(
    val usuario: Usuario? = null,
    val loginForm: LoginFormState = LoginFormState(),
    val canciones: List<Cancion> = emptyList(),
    val cancionForm: Cancion = Cancion(),
    val cargando: Boolean = false,
    val error: String? = null
)