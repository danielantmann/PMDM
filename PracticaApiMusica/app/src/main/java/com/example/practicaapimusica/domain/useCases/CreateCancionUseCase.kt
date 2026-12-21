package com.example.practicaapimusica.domain.useCases

import com.example.practicaapimusica.data.common.NetworkResult
import com.example.practicaapimusica.data.repositories.MusicaRepository
import com.example.practicaapimusica.domain.model.Cancion
import javax.inject.Inject

class CreateCancionUseCase @Inject constructor(
    private val repo: MusicaRepository
) {
    suspend operator fun invoke(cancion: Cancion): NetworkResult<Cancion> =
        repo.createCancion(cancion)
}