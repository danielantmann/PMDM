package com.example.practicaapimusica.domain.useCases

import com.example.practicaapimusica.data.common.NetworkResult
import com.example.practicaapimusica.data.repositories.UsuarioRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val repo: UsuarioRepository
) {
    suspend operator fun invoke(): NetworkResult<Unit> = repo.logout()
}