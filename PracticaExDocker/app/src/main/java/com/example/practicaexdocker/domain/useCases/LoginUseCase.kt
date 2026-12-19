package com.example.practicaexdocker.domain.useCases

import com.example.practicaexdocker.data.common.NetworkResult
import com.example.practicaexdocker.data.repositories.UsuarioRepository
import com.example.practicaexdocker.domain.model.Usuario
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repo: UsuarioRepository
) {
    suspend operator fun invoke(username: String, password: String): NetworkResult<Usuario> =
        repo.login(username, password)
}