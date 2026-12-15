package com.example.redoexmancompose.di

import com.example.redoexmancompose.domain.useCases.AddLibroUseCase
import com.example.redoexmancompose.domain.useCases.CargarPersonasUseCase
import com.example.redoexmancompose.domain.useCases.DeleteLibroUseCase
import com.example.redoexmancompose.domain.useCases.DeletePersonaUseCase

object AppModule {
    val cargarPersonasUseCase: CargarPersonasUseCase = CargarPersonasUseCase()
    val addLibroUseCase: AddLibroUseCase = AddLibroUseCase()
    val deleteLibroUseCase: DeleteLibroUseCase = DeleteLibroUseCase()
    val deletePersonaUseCase: DeletePersonaUseCase = DeletePersonaUseCase()
}