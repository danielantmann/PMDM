package com.example.redoexmancompose.domain.useCases

import com.example.redoexmancompose.data.BibliotecaData
import com.example.redoexmancompose.domain.model.Persona

class CargarPersonasUseCase {
    fun getPersonas(): List<Persona> = BibliotecaData.getPersonas()
}