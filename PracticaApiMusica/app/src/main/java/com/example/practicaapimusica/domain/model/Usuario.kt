package com.example.practicaapimusica.domain.model

data class Usuario(
    val id: Int = 0,
    val username: String = "",
    val email: String = "",
    val nombre: String = "",
    val roles: List<String> = emptyList()
)