package com.example.practicaapimusica.domain.useCases

import com.example.practicaapimusica.data.common.NetworkResult
import com.example.practicaapimusica.data.repositories.UsuarioRepository
import com.example.practicaapimusica.domain.model.Usuario
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repo: UsuarioRepository
) {
    suspend operator fun invoke(
        name: String,
        password: String,
        nombre: String,
        email: String
    ): NetworkResult<Usuario> = repo.register(name, password, nombre, email)
}