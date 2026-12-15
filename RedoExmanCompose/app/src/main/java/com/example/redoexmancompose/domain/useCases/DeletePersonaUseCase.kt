package com.example.redoexmancompose.domain.useCases

import com.example.redoexmancompose.data.BibliotecaData

class DeletePersonaUseCase {
    fun deletePersona(personaId: Long): Result<Unit> = BibliotecaData.deletePersona(personaId)
}