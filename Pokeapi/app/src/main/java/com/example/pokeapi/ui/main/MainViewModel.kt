package com.example.pokeapi.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeapi.data.common.NetworkResult
import com.example.pokeapi.domain.useCases.GetPokemonConEvolucionesUseCase
import com.example.pokeapi.domain.useCases.GetPokemonsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val getPokemonsUseCase: GetPokemonsUseCase,
    private val getPokemonConEvolucionesUseCase: GetPokemonConEvolucionesUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    init {
        cargarPokemons()
    }

    /**
     * Carga todos los Pokémon en una sola petición.
     * El endpoint solo devuelve name+url, así que ~1300 items es ligero.
     */
    fun cargarPokemons() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = getPokemonsUseCase(limit = 1500, offset = 0)) {
                is NetworkResult.Success -> _state.update {
                    it.copy(pokemons = r.data, loading = false)
                }
                is NetworkResult.Error -> _state.update {
                    it.copy(error = r.message, loading = false)
                }
                is NetworkResult.Loading -> _state.update { it.copy(loading = true) }
            }
        }
    }

    fun onSelectPokemon(id: Int, nombre: String) {
        _state.update { it.copy(seleccionadoId = id) }
        cargarDetalleYEvos(nombre)
    }

    fun onTextoBusquedaChange(v: String) {
        _state.update { it.copy(textoBusqueda = v) }
    }

    fun onBuscar() {
        val nombre = _state.value.textoBusqueda.trim().lowercase()
        if (nombre.isEmpty()) {
            _state.update { it.copy(error = "Escribe un nombre para buscar") }
            return
        }
        cargarDetalleYEvos(nombre)
    }

    private fun cargarDetalleYEvos(nombre: String) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }

            when (val r = getPokemonConEvolucionesUseCase(nombre)) {
                is NetworkResult.Success -> {
                    val (detalle, evoluciones) = r.data
                    _state.update { st ->
                        st.copy(
                            seleccionadoId = detalle.id,
                            detalle = detalle,
                            evoluciones = evoluciones,
                            loading = false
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

    fun clearError() = _state.update { it.copy(error = null) }
}