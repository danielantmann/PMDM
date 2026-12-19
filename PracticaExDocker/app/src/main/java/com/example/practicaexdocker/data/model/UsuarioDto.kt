package com.example.practicaexdocker.data.model

import com.example.practicaexdocker.domain.model.Usuario

data class UsuarioDto(
    val id: Int = 0,
    val username: String = "",
    val nombre: String = "",
    val email: String = ""
) {
    fun toDomain() = Usuario(id, username, nombre, email)
}