package com.example.apilista.domain.usecases

import com.example.apilista.data.repositories.PersonajeRepository
import com.example.apilista.domain.model.Personaje
import javax.inject.Inject

class BorrarPersonajeUseCase @Inject constructor(
    private val repo: PersonajeRepository
) {
    suspend operator fun invoke(id: Int) = repo.deletePersonaje(id)
}