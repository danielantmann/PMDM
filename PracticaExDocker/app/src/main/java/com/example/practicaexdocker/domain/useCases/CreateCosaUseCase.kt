package com.example.practicaexdocker.domain.useCases

import com.example.practicaexdocker.data.common.NetworkResult
import com.example.practicaexdocker.data.repositories.CosasRepository
import com.example.practicaexdocker.domain.model.Cosa
import javax.inject.Inject

class CreateCosaUseCase @Inject constructor(
    private val repo: CosasRepository
) {
    suspend operator fun invoke(cosa: Cosa): NetworkResult<Cosa> = repo.createCosa(cosa)
}