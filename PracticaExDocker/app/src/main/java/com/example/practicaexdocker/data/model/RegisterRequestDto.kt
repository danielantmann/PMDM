package com.example.practicaexdocker.data.model

data class RegisterRequestDto(
    val username: String,
    val password: String,
    val email: String,
    val nombre: String
)