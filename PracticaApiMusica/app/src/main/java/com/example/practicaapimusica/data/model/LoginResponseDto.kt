package com.example.practicaapimusica.data.model

data class LoginResponseDto(
    val success: Boolean = false,
    val message: String = "",
    val usuario: UsuarioDto = UsuarioDto()
)