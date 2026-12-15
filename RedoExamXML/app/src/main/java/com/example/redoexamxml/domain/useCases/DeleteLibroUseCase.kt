package com.example.redoexamxml.domain.useCases

import com.example.redoexamxml.data.BibliotecaData

class DeleteLibroUseCase {
    fun deleteLibro(personaId: Long, libroId: Long) = BibliotecaData.deleteLibro(personaId, libroId)
}