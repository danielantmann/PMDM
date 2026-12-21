package com.example.practicaapimusica.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicaapimusica.data.common.NetworkResult
import com.example.practicaapimusica.domain.model.Cancion
import com.example.practicaapimusica.domain.useCases.CreateCancionUseCase
import com.example.practicaapimusica.domain.useCases.DeleteCancionUseCase
import com.example.practicaapimusica.domain.useCases.GetMisCancionesUseCase
import com.example.practicaapimusica.domain.useCases.LoginUseCase
import com.example.practicaapimusica.domain.useCases.LogoutUseCase
import com.example.practicaapimusica.domain.useCases.RegisterUseCase
import com.example.practicaapimusica.domain.useCases.UpdateCancionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getMisCancionesUseCase: GetMisCancionesUseCase,
    private val createCancionUseCase: CreateCancionUseCase,
    private val updateCancionUseCase: UpdateCancionUseCase,
    private val deleteCancionUseCase: DeleteCancionUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    // ── Login ──
    fun onNameChange(v: String) =
        _state.update { it.copy(loginForm = it.loginForm.copy(name = v)) }

    fun onPasswordChange(v: String) =
        _state.update { it.copy(loginForm = it.loginForm.copy(password = v)) }

    fun onEmailChange(v: String) =
        _state.update { it.copy(loginForm = it.loginForm.copy(email = v)) }

    fun onNombreChange(v: String) =
        _state.update { it.copy(loginForm = it.loginForm.copy(nombre = v)) }

    // ── Formulario de canción ──
    fun onTituloChange(v: String) =
        _state.update { it.copy(cancionForm = it.cancionForm.copy(titulo = v)) }

    fun onBandaChange(v: String) =
        _state.update { it.copy(cancionForm = it.cancionForm.copy(banda = v)) }

    fun onAnioChange(v: String) =
        _state.update { it.copy(cancionForm = it.cancionForm.copy(anio = v.toIntOrNull() ?: 0)) }

    fun onGeneroIdChange(v: String) =
        _state.update { it.copy(cancionForm = it.cancionForm.copy(generoId = v.toIntOrNull() ?: 1)) }

    // Limpia el formulario para crear una canción nueva sin tener que borrar/actualizar
    fun onNuevaCancion() {
        _state.update { it.copy(cancionForm = Cancion()) }
    }

    fun clearError() = _state.update { it.copy(error = null) }

    // ── Login ──
    fun onLogin() {
        val s = _state.value
        if (s.cargando) return
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = loginUseCase(s.loginForm.name, s.loginForm.password)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(usuario = r.data, cargando = false) }
                    cargarCanciones()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    // Disponible por si luego añadimos UI de registro
    fun onRegister() {
        val s = _state.value
        if (s.cargando) return
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = registerUseCase(
                s.loginForm.name, s.loginForm.password, s.loginForm.nombre, s.loginForm.email
            )) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(usuario = r.data, cargando = false) }
                    cargarCanciones()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    fun onLogout() {
        viewModelScope.launch {
            logoutUseCase()
            _state.value = MainState()
        }
    }

    private fun cargarCanciones() {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = getMisCancionesUseCase()) {
                is NetworkResult.Success ->
                    _state.update { it.copy(canciones = r.data, cargando = false) }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    fun onSelectCancion(cancion: Cancion) =
        _state.update { it.copy(cancionForm = cancion) }

    fun onCrear() {
        val s = _state.value
        if (s.cargando || s.usuario == null) return
        val nueva = s.cancionForm.copy(id = 0)
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = createCancionUseCase(nueva)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(cargando = false, cancionForm = Cancion()) }
                    cargarCanciones()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    fun onActualizar() {
        val s = _state.value
        if (s.cargando || s.usuario == null || s.cancionForm.id == 0) return
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = updateCancionUseCase(s.cancionForm)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(cargando = false, cancionForm = Cancion()) }
                    cargarCanciones()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    // Acepta una canción concreta (icono de la tarjeta) o usa la del formulario
    fun onBorrar(cancion: Cancion = _state.value.cancionForm) {
        val s = _state.value
        if (s.cargando || cancion.id == 0) return
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = deleteCancionUseCase(cancion.id)) {
                is NetworkResult.Success -> {
                    val formLimpio =
                        if (s.cancionForm.id == cancion.id) Cancion() else s.cancionForm
                    _state.update { it.copy(cargando = false, cancionForm = formLimpio) }
                    cargarCanciones()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }
}