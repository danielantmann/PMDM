package com.example.practicaexdocker.data.model

data class RegisterResponseDto(
    val success: Boolean = false,
    val usuario: UsuarioDto = UsuarioDto(),
    val message: String = ""
)