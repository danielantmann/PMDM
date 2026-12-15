package com.example.redoexamxml.domain.useCases

import com.example.redoexamxml.data.BibliotecaData

class DeletePersonaUseCase {
    fun deletePersona(personaId: Long): Result<Unit> = BibliotecaData.deletePersona(personaId)
}