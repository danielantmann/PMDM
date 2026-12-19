package com.example.practicaexdocker.domain.useCases

import com.example.practicaexdocker.data.common.NetworkResult
import com.example.practicaexdocker.data.repositories.CosasRepository
import com.example.practicaexdocker.domain.model.Cosa
import javax.inject.Inject

class GetCosasUseCase @Inject constructor(
    private val repo: CosasRepository
) {
    suspend operator fun invoke(): NetworkResult<List<Cosa>> = repo.getCosas()
}