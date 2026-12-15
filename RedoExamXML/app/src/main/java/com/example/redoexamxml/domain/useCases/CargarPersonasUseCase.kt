package com.example.redoexamxml.domain.useCases

import com.example.redoexamxml.data.BibliotecaData
import com.example.redoexamxml.domain.model.Persona

class CargarPersonasUseCase {
    fun getPersonas(): List<Persona> = BibliotecaData.getPersonas()
}