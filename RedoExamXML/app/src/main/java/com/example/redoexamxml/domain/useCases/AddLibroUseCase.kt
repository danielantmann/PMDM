package com.example.redoexamxml.domain.useCases

import com.example.redoexamxml.data.BibliotecaData
import com.example.redoexamxml.domain.model.Libro

class AddLibroUseCase {
    fun addLibro(personaId: Long, libro: Libro) = BibliotecaData.addOrUpdateLibro(personaId, libro)
}