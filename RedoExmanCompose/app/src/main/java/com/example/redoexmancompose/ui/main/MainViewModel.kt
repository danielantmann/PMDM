package com.example.redoexmancompose.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.redoexmancompose.domain.model.Libro
import com.example.redoexmancompose.domain.useCases.AddLibroUseCase
import com.example.redoexmancompose.domain.useCases.CargarPersonasUseCase
import com.example.redoexmancompose.domain.useCases.DeleteLibroUseCase
import com.example.redoexmancompose.domain.useCases.DeletePersonaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val cargarPersonasUseCase: CargarPersonasUseCase,
    private val addLibroUseCase: AddLibroUseCase,
    private val deleteLibroUseCase: DeleteLibroUseCase,
    private val deletePersonaUseCase: DeletePersonaUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    init {
        cargarDatos(seleccionarPrimera = true)
    }

    private fun cargarDatos(seleccionarPrimera: Boolean = false) {
        viewModelScope.launch {
            val listaPersonas = cargarPersonasUseCase.getPersonas()
            _state.update { actual ->
                val personaId = when {
                    actual.personaSeleccionadaId != null &&
                            listaPersonas.any { it.id == actual.personaSeleccionadaId } -> actual.personaSeleccionadaId
                    seleccionarPrimera -> listaPersonas.firstOrNull()?.id
                    else -> listaPersonas.firstOrNull()?.id
                }

                val librosActuales = listaPersonas.find { it.id == personaId }?.libros ?: emptyList()
                val libroId = actual.libroSeleccionadoId?.takeIf { id -> librosActuales.any { it.id == id } }

                actual.copy(
                    personas = listaPersonas,
                    personaSeleccionadaId = personaId,
                    libroSeleccionadoId = libroId
                )
            }
        }
    }

    fun onSelectPersona(personaId: Long) {
        _state.update {
            it.copy(
                personaSeleccionadaId = personaId,
                libroSeleccionadoId = null,
                error = null,
                mensaje = null
            )
        }
    }

    fun onSelectLibro(libroId: Long) {
        _state.update { actual ->
            val nuevoSeleccionado = if (actual.libroSeleccionadoId == libroId) null else libroId
            actual.copy(
                libroSeleccionadoId = nuevoSeleccionado,
                error = null,
                mensaje = null
            )
        }
    }

    fun onChangeNuevoLibro(libro: Libro) {
        _state.update {
            it.copy(
                nuevoLibro = libro,
                error = null,
                mensaje = null
            )
        }
    }

    fun onAddLibro() {
        val actual = _state.value
        val personaId = actual.personaSeleccionadaId
        if (personaId == null) {
            _state.update { it.copy(error = "Selecciona una persona primero", mensaje = null) }
            return
        }

        val form = actual.nuevoLibro
        if (form.titulo.isBlank()) {
            _state.update { it.copy(error = "El título es obligatorio", mensaje = null) }
            return
        }
        if (form.autor.isBlank()) {
            _state.update { it.copy(error = "El autor es obligatorio", mensaje = null) }
            return
        }

        viewModelScope.launch {
            addLibroUseCase.addLibro(personaId, form.copy(id = 0L))
            cargarDatos()
            _state.update {
                it.copy(
                    nuevoLibro = Libro(genero = form.genero),
                    error = null,
                    mensaje = "Libro añadido"
                )
            }
        }
    }

    fun onToggleLeidoLibro(libro: Libro) {
        val personaId = _state.value.personaSeleccionadaId ?: return
        viewModelScope.launch {
            val libroModificado = libro.copy(isLeido = !libro.isLeido)
            addLibroUseCase.addLibro(personaId, libroModificado)
            cargarDatos()
            _state.update {
                it.copy(
                    error = null,
                    mensaje = if (libroModificado.isLeido) "Marcado como leído" else "Marcado como no leído"
                )
            }
        }
    }

    fun onDeleteLibro(libroId: Long) {
        val personaId = _state.value.personaSeleccionadaId ?: return
        viewModelScope.launch {
            deleteLibroUseCase.deleteLibro(personaId, libroId)
            cargarDatos()
            _state.update {
                it.copy(
                    libroSeleccionadoId = null,
                    error = null,
                    mensaje = "Libro eliminado"
                )
            }
        }
    }

    fun onDeletePersona() {
        val personaId = _state.value.personaSeleccionadaId
        if (personaId == null) {
            _state.update { it.copy(error = "Selecciona una persona primero", mensaje = null) }
            return
        }

        viewModelScope.launch {
            val resultado = deletePersonaUseCase.deletePersona(personaId)
            resultado.onSuccess {
                cargarDatos(seleccionarPrimera = true)
                _state.update {
                    it.copy(
                        error = null,
                        mensaje = "Persona eliminada"
                    )
                }
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        error = e.message ?: "No se puede borrar la persona",
                        mensaje = null
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _state.update { it.copy(error = null, mensaje = null) }
    }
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