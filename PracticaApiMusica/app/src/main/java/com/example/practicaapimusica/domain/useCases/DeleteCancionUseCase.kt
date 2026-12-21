package com.example.practicaapimusica.domain.useCases

import com.example.practicaapimusica.data.common.NetworkResult
import com.example.practicaapimusica.data.repositories.MusicaRepository
import javax.inject.Inject

class DeleteCancionUseCase @Inject constructor(
    private val repo: MusicaRepository
) {
    suspend operator fun invoke(id: Int): NetworkResult<Unit> = repo.deleteCancion(id)
}