package com.example.practicaapimusica.domain.useCases

import com.example.practicaapimusica.data.common.NetworkResult
import com.example.practicaapimusica.data.repositories.MusicaRepository
import com.example.practicaapimusica.domain.model.Cancion
import javax.inject.Inject

class GetMisCancionesUseCase @Inject constructor(
    private val repo: MusicaRepository
) {
    suspend operator fun invoke(): NetworkResult<List<Cancion>> = repo.getMisCanciones()
}