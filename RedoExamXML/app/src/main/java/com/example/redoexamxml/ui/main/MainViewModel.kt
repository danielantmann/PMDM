package com.example.redoexamxml.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.redoexamxml.domain.model.Libro
import com.example.redoexamxml.domain.useCases.AddLibroUseCase
import com.example.redoexamxml.domain.useCases.CargarPersonasUseCase
import com.example.redoexamxml.domain.useCases.DeleteLibroUseCase
import com.example.redoexamxml.domain.useCases.DeletePersonaUseCase

class MainViewModel(
    private val cargarPersonasUseCase: CargarPersonasUseCase,
    private val addLibroUseCase: AddLibroUseCase,
    private val deleteLibroUseCase: DeleteLibroUseCase,
    private val deletePersonaUseCase: DeletePersonaUseCase
) : ViewModel() {

    private val _state = MutableLiveData(MainState())
    val state: LiveData<MainState> = _state

    init {
        handleCargarPersonas()
    }

    fun handleCargarPersonas() {
        val lista = cargarPersonasUseCase.getPersonas()
        val actual = _state.value ?: MainState()
        val seleccionadaId = actual.personaSeleccionadaId ?: lista.firstOrNull()?.id
        _state.value = actual.copy(
            personas = lista,
            personaSeleccionadaId = seleccionadaId
        )
    }

    fun handleSelectPersona(personaId: Long) {
        val actual = _state.value ?: return
        _state.value = actual.copy(
            personaSeleccionadaId = personaId,
            libroSeleccionadoId = null,
            error = null,
            mensaje = null
        )
    }

    fun handleSelectLibro(libroId: Long) {
        val actual = _state.value ?: return
        val nuevoId = if (actual.libroSeleccionadoId == libroId) null else libroId
        _state.value = actual.copy(
            libroSeleccionadoId = nuevoId,
            error = null,
            mensaje = null
        )
    }

    fun handleFormChange(titulo: String, autor: String, isLeido: Boolean, genero: String) {
        val actual = _state.value ?: return
        _state.value = actual.copy(
            nuevoLibro = actual.nuevoLibro.copy(
                titulo = titulo,
                autor = autor,
                isLeido = isLeido,
                genero = genero
            ),
            error = null,
            mensaje = null
        )
    }

    fun handleAddLibro() {
        val actual = _state.value ?: return
        val personaId = actual.personaSeleccionadaId
        if (personaId == null) {
            _state.value = actual.copy(error = "Selecciona una persona", mensaje = null)
            return
        }

        val form = actual.nuevoLibro
        if (form.titulo.isBlank()) {
            _state.value = actual.copy(error = "El título es obligatorio", mensaje = null)
            return
        }
        if (form.autor.isBlank()) {
            _state.value = actual.copy(error = "El autor es obligatorio", mensaje = null)
            return
        }

        addLibroUseCase.addLibro(personaId, form.copy(id = 0L))
        val listaActualizada = cargarPersonasUseCase.getPersonas()

        _state.value = actual.copy(
            personas = listaActualizada,
            nuevoLibro = Libro(genero = form.genero),
            error = null,
            mensaje = "Libro añadido"
        )
    }

    fun handleToggleLeidoLibro(libro: Libro) {
        val actual = _state.value ?: return
        val personaId = actual.personaSeleccionadaId ?: return
        addLibroUseCase.addLibro(personaId, libro.copy(isLeido = !libro.isLeido))
        val listaActualizada = cargarPersonasUseCase.getPersonas()

        _state.value = actual.copy(
            personas = listaActualizada,
            error = null,
            mensaje = if (!libro.isLeido) "Marcado como leído" else "Marcado como no leído"
        )
    }

    fun handleDeleteLibro(libroId: Long) {
        val actual = _state.value ?: return
        val personaId = actual.personaSeleccionadaId ?: return
        deleteLibroUseCase.deleteLibro(personaId, libroId)
        val listaActualizada = cargarPersonasUseCase.getPersonas()
        val nuevaSeleccion = if (actual.libroSeleccionadoId == libroId) null else actual.libroSeleccionadoId

        _state.value = actual.copy(
            personas = listaActualizada,
            libroSeleccionadoId = nuevaSeleccion,
            error = null,
            mensaje = "Libro eliminado"
        )
    }

    fun handleDeletePersona() {
        val actual = _state.value ?: return
        val personaId = actual.personaSeleccionadaId
        if (personaId == null) {
            _state.value = actual.copy(error = "Selecciona una persona", mensaje = null)
            return
        }

        val resultado = deletePersonaUseCase.deletePersona(personaId)
        resultado.fold(
            onSuccess = {
                val listaActualizada = cargarPersonasUseCase.getPersonas()
                _state.value = actual.copy(
                    personas = listaActualizada,
                    personaSeleccionadaId = listaActualizada.firstOrNull()?.id,
                    libroSeleccionadoId = null,
                    error = null,
                    mensaje = "Persona eliminada"
                )
            },
            onFailure = { throwable ->
                _state.value = actual.copy(
                    error = throwable.message ?: "No se puede borrar la persona",
                    mensaje = null
                )
            }
        )
    }

    fun clearMessages() {
        val actual = _state.value ?: return
        _state.value = actual.copy(error = null, mensaje = null)
    }

    class MainViewModelFactory(
        private val cargarPersonasUseCase: CargarPersonasUseCase,
        private val addLibroUseCase: AddLibroUseCase,
        private val deleteLibroUseCase: DeleteLibroUseCase,
        private val deletePersonaUseCase: DeletePersonaUseCase
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MainViewModel(
                    cargarPersonasUseCase,
                    addLibroUseCase,
                    deleteLibroUseCase,
                    deletePersonaUseCase
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}