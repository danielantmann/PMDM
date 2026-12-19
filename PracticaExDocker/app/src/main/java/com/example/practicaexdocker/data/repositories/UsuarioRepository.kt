package com.example.practicaexdocker.data.repositories

import com.example.practicaexdocker.data.common.DataConstantes
import com.example.practicaexdocker.data.common.ErrorHandler
import com.example.practicaexdocker.data.common.NetworkResult
import com.example.practicaexdocker.data.model.LoginRequestDto
import com.example.practicaexdocker.data.model.RegisterRequestDto
import com.example.practicaexdocker.data.remote.api.ApiService
import com.example.practicaexdocker.domain.model.Usuario
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class UsuarioRepository @Inject constructor(
    @Named("cosas") private val api: ApiService
) {

    suspend fun login(username: String, password: String): NetworkResult<Usuario> {
        return try {
            val resp = api.login(LoginRequestDto(username, password))
            if (resp.success) {
                NetworkResult.Success(resp.usuario.toDomain())
            } else {
                NetworkResult.Error(resp.message.ifBlank { DataConstantes.ERROR_CREDENCIALES })
            }
        } catch (e: HttpException) {
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        } catch (e: IOException) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: DataConstantes.DEFAULT_ERROR_MESSAGE)
        }
    }

    suspend fun register(
        username: String,
        password: String,
        email: String,
        nombre: String
    ): NetworkResult<Usuario> {
        return try {
            val resp = api.register(RegisterRequestDto(username, password, email, nombre))
            if (resp.success) {
                NetworkResult.Success(resp.usuario.toDomain())
            } else {
                NetworkResult.Error(resp.message.ifBlank { DataConstantes.ERROR_REGISTRO })
            }
        } catch (e: HttpException) {
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        } catch (e: IOException) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: DataConstantes.DEFAULT_ERROR_MESSAGE)
        }
    }
}