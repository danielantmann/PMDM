package com.example.apilista.domain.usecases

import com.example.apilista.data.repositories.PersonajeRepository
import javax.inject.Inject

class GetPersonajeByIdUseCase @Inject constructor(
    private val repo: PersonajeRepository
) {
    suspend operator fun invoke(id: Int) = repo.getPersonajeById(id)
}