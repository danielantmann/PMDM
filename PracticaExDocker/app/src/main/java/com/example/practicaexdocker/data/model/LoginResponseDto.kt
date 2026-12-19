package com.example.practicaexdocker.data.model

data class LoginResponseDto(
    val success: Boolean = false,
    val usuario: UsuarioDto = UsuarioDto(),
    val message: String = ""
)