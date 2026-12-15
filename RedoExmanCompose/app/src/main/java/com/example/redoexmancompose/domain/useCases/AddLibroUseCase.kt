package com.example.redoexmancompose.domain.useCases

import com.example.redoexmancompose.data.BibliotecaData
import com.example.redoexmancompose.domain.model.Libro

class AddLibroUseCase {
    fun addLibro(personaId: Long, libro: Libro) = BibliotecaData.addOrUpdateLibro(personaId, libro)
}