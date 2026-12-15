package com.example.redoexamxml.di

import com.example.redoexamxml.domain.useCases.AddLibroUseCase
import com.example.redoexamxml.domain.useCases.CargarPersonasUseCase
import com.example.redoexamxml.domain.useCases.DeleteLibroUseCase
import com.example.redoexamxml.domain.useCases.DeletePersonaUseCase

object AppModule {
    val cargarPersonasUseCase: CargarPersonasUseCase = CargarPersonasUseCase()
    val addLibroUseCase: AddLibroUseCase = AddLibroUseCase()
    val deleteLibroUseCase: DeleteLibroUseCase = DeleteLibroUseCase()
    val deletePersonaUseCase: DeletePersonaUseCase = DeletePersonaUseCase()
}