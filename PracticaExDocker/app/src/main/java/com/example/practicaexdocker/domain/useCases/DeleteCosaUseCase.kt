package com.example.practicaexdocker.domain.useCases

import com.example.practicaexdocker.data.common.NetworkResult
import com.example.practicaexdocker.data.repositories.CosasRepository
import javax.inject.Inject

class DeleteCosaUseCase @Inject constructor(
    private val repo: CosasRepository
) {
    suspend operator fun invoke(id: Int): NetworkResult<Unit> = repo.deleteCosa(id)
}