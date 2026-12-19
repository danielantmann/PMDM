package com.example.practicaexdocker.domain.useCases

import com.example.practicaexdocker.data.common.NetworkResult
import com.example.practicaexdocker.data.repositories.UsuarioRepository
import com.example.practicaexdocker.domain.model.Usuario
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repo: UsuarioRepository
) {
    suspend operator fun invoke(
        username: String,
        password: String,
        email: String,
        nombre: String
    ): NetworkResult<Usuario> = repo.register(username, password, email, nombre)
}