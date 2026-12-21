package com.example.practicaapimusica.data.model

import com.example.practicaapimusica.domain.model.Usuario

data class UsuarioDto(
    val id: Int = 0,
    val username: String = "",
    val email: String? = null,
    val nombre: String? = null,
    val roles: List<String> = emptyList()
) {
    fun toDomain() = Usuario(
        id = id,
        username = username,
        email = email ?: "",
        nombre = nombre ?: "",
        roles = roles
    )
}