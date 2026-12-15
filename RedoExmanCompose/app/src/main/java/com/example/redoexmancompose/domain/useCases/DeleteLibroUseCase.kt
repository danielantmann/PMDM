package com.example.redoexmancompose.domain.useCases

import com.example.redoexmancompose.data.BibliotecaData

class DeleteLibroUseCase {
    fun deleteLibro(personaId: Long, libroId: Long) = BibliotecaData.deleteLibro(personaId, libroId)
}