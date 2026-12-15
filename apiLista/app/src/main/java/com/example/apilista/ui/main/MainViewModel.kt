package com.example.apilista.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apilista.data.commons.NetworkResult
import com.example.apilista.domain.model.Personaje
import com.example.apilista.domain.usecases.BorrarPersonajeUseCase
import com.example.apilista.domain.usecases.GetPersonajeByIdUseCase
import com.example.apilista.domain.usecases.GetPersonajesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getPersonajesUseCase: GetPersonajesUseCase,
    private val getPersonajeByIdUseCase: GetPersonajeByIdUseCase,
    private val borrarPersonajeUseCase: BorrarPersonajeUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    init {
        cargarPersonajes()
    }

    fun cargarPersonajes() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = getPersonajesUseCase()) {
                is NetworkResult.Success -> {
                    val lista = r.data
                    _state.update {
                        it.copy(
                            personajes = lista,
                            loading = false,
                            personaSeleccionadaId = lista.firstOrNull()?.id,
                            detalle = lista.firstOrNull()
                        )
                    }
                }
                is NetworkResult.Error -> _state.update {
                    it.copy(error = r.message, loading = false)
                }
                is NetworkResult.Loading -> _state.update { it.copy(loading = true) }
            }
        }
    }

    fun onSelectPersona(id: Int) {
        _state.update { s ->
            val p = s.personajes.firstOrNull { it.id == id }
            s.copy(personaSeleccionadaId = id, detalle = p, error = null)
        }
    }

    fun onIdBuscarChange(v: String) = _state.update { it.copy(idBuscar = v) }

    fun onBuscarPorId() {
        val id = _state.value.idBuscar.toIntOrNull()
        if (id == null) {
            _state.update { it.copy(error = "ID inválido") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = getPersonajeByIdUseCase(id)) {
                is NetworkResult.Success -> _state.update {
                    it.copy(
                        detalle = r.data,
                        personaSeleccionadaId = r.data.id,
                        loading = false
                    )
                }
                is NetworkResult.Error -> _state.update {
                    it.copy(error = r.message, loading = false, detalle = null)
                }
                is NetworkResult.Loading -> _state.update { it.copy(loading = true) }
            }
        }
    }

    fun onBorrarSeleccionado() {
        val sel = _state.value.personaSeleccionadaId ?: return
        viewModelScope.launch {
            _state.update { it.copy(loading = true) }
            when (val r = borrarPersonajeUseCase(sel)) {
                is NetworkResult.Success -> _state.update { s ->
                    val nuevos = s.personajes.filterNot { it.id == sel }
                    s.copy(
                        personajes = nuevos,
                        personaSeleccionadaId = nuevos.firstOrNull()?.id,
                        detalle = nuevos.firstOrNull(),
                        loading = false,
                        mensaje = "Personaje eliminado"
                    )
                }
                is NetworkResult.Error -> _state.update {
                    it.copy(error = r.message, loading = false)
                }
                is NetworkResult.Loading -> _state.update { it.copy(loading = true) }
            }
        }
    }

    fun onNombreNuevo(v: String) = _state.update { it.copy(nombreNuevo = v) }
    fun onEspecieNueva(v: String) = _state.update { it.copy(especieNueva = v) }

    fun onAddPersonaje() {
        val s = _state.value
        if (s.nombreNuevo.isBlank()) {
            _state.update { it.copy(error = "Nombre obligatorio") }
            return
        }
        val nuevo = Personaje(
            id = (s.personajes.maxOfOrNull { it.id } ?: 0) + 1,
            nombre = s.nombreNuevo.trim(),
            especie = s.especieNueva.ifBlank { "Human" },
            estado = "Alive",
            imagen = "https://rickandmortyapi.com/api/character/avatar/1.jpeg"
        )
        _state.update {
            it.copy(
                personajes = it.personajes + nuevo,
                personaSeleccionadaId = nuevo.id,
                detalle = nuevo,
                nombreNuevo = "",
                error = null,
                mensaje = "Personaje añadido"
            )
        }
    }

    fun onClearMessages() = _state.update { it.copy(error = null, mensaje = null) }
}