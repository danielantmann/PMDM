package com.example.practicaexdocker.ui.main

import com.example.practicaexdocker.domain.model.Cosa
import com.example.practicaexdocker.domain.model.Usuario

data class LoginFormState(
    val username: String = "",
    val password: String = "",
    val email: String = "",
    val nombre: String = "",
    val modoRegistro: Boolean = false
)

data class MainState(
    // Sesión
    val usuario: Usuario? = null,

    // Formulario login/registro agrupado
    val loginForm: LoginFormState = LoginFormState(),

    // Lista
    val cosas: List<Cosa> = emptyList(),

    // Formulario CRUD directamente como Cosa
    // id == 0 -> nueva (Crear); id != 0 -> seleccionada (Actualizar/Borrar)
    val cosaForm: Cosa = Cosa(),

    val cargando: Boolean = false,
    val error: String? = null
)