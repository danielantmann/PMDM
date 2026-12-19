package com.example.practicaexdocker.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practicaexdocker.data.common.NetworkResult
import com.example.practicaexdocker.domain.model.Cosa
import com.example.practicaexdocker.domain.useCases.CreateCosaUseCase
import com.example.practicaexdocker.domain.useCases.DeleteCosaUseCase
import com.example.practicaexdocker.domain.useCases.GetCosasUseCase
import com.example.practicaexdocker.domain.useCases.LoginUseCase
import com.example.practicaexdocker.domain.useCases.RegisterUseCase
import com.example.practicaexdocker.domain.useCases.UpdateCosaUseCase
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
    private val getCosasUseCase: GetCosasUseCase,
    private val createCosaUseCase: CreateCosaUseCase,
    private val updateCosaUseCase: UpdateCosaUseCase,
    private val deleteCosaUseCase: DeleteCosaUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    // ── Campos de login/registro ──
    fun onUsernameChange(v: String) =
        _state.update { it.copy(loginForm = it.loginForm.copy(username = v)) }

    fun onPasswordChange(v: String) =
        _state.update { it.copy(loginForm = it.loginForm.copy(password = v)) }

    fun onEmailChange(v: String) =
        _state.update { it.copy(loginForm = it.loginForm.copy(email = v)) }

    fun onNombreChange(v: String) =
        _state.update { it.copy(loginForm = it.loginForm.copy(nombre = v)) }

    // ── Campos del formulario de Cosa ──
    fun onNombreCosaChange(v: String) =
        _state.update { it.copy(cosaForm = it.cosaForm.copy(nombre = v)) }

    fun onDescripcionCosaChange(v: String) =
        _state.update { it.copy(cosaForm = it.cosaForm.copy(descripcion = v)) }

    fun clearError() = _state.update { it.copy(error = null) }

    // ── Login ──
    fun onLogin() {
        if (_state.value.cargando) return
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = loginUseCase(s.loginForm.username, s.loginForm.password)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(usuario = r.data, cargando = false) }
                    cargarCosas()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    // ── Registro (al registrarse entra directo) ──
    fun onRegister() {
        if (_state.value.cargando) return
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = registerUseCase(
                s.loginForm.username,
                s.loginForm.password,
                s.loginForm.email,
                s.loginForm.nombre
            )) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(usuario = r.data, cargando = false) }
                    cargarCosas()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    // ── Logout ──
    fun onLogout() {
        _state.value = MainState()
    }

    // ── Cargar cosas ──
    private fun cargarCosas() {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = getCosasUseCase()) {
                is NetworkResult.Success -> {
                    // Si la API devuelve las cosas de TODOS los usuarios,
                    // descomenta esta línea para quedarte solo con las del usuario logueado:
                    // val userId = _state.value.usuario?.id
                    // val filtradas = r.data.filter { it.userId == userId }

                    _state.update { it.copy(cosas = r.data, cargando = false) }
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    // ── Seleccionar item de la lista (rellena el formulario) ──
    fun onSelectCosa(cosa: Cosa) =
        _state.update { it.copy(cosaForm = cosa) }

    // ── Crear ──
    fun onCrear() {
        val s = _state.value
        if (s.cargando) return
        val usuario = s.usuario ?: return
        val nueva = s.cosaForm.copy(id = 0, userId = usuario.id)

        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = createCosaUseCase(nueva)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(cargando = false, cosaForm = Cosa()) }
                    cargarCosas()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    // ── Actualizar ──
    fun onActualizar() {
        val s = _state.value
        if (s.cargando) return
        val usuario = s.usuario ?: return
        if (s.cosaForm.id == 0) return

        // Mantenemos el dueño original si la cosa ya tenía userId; si no, el del usuario logueado
        val editada = s.cosaForm.copy(
            userId = if (s.cosaForm.userId != 0) s.cosaForm.userId else usuario.id
        )

        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = updateCosaUseCase(editada)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(cargando = false, cosaForm = Cosa()) }
                    cargarCosas()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    // ── Borrar ──
    fun onBorrar() {
        val s = _state.value
        if (s.cargando) return
        if (s.cosaForm.id == 0) return

        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = deleteCosaUseCase(s.cosaForm.id)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(cargando = false, cosaForm = Cosa()) }
                    cargarCosas()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(cargando = false, error = r.message) }
                is NetworkResult.Loading -> Unit
            }
        }
    }
}