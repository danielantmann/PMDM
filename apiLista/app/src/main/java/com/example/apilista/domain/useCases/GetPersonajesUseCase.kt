package com.example.apilista.domain.usecases

import com.example.apilista.data.repositories.PersonajeRepository
import javax.inject.Inject

class GetPersonajesUseCase @Inject constructor(
    private val repo: PersonajeRepository
) {
    suspend operator fun invoke() = repo.getPersonajes()
}