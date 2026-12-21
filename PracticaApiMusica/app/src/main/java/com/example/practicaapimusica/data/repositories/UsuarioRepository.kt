package com.example.practicaapimusica.data.repositories

import com.example.practicaapimusica.data.common.DataConstantes
import com.example.practicaapimusica.data.common.ErrorHandler
import com.example.practicaapimusica.data.common.NetworkResult
import com.example.practicaapimusica.data.model.LoginRequestDto
import com.example.practicaapimusica.data.model.RegisterRequestDto
import com.example.practicaapimusica.data.remote.api.ApiService
import com.example.practicaapimusica.domain.model.Usuario
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class UsuarioRepository @Inject constructor(
    @Named("musica") private val api: ApiService
) {

    suspend fun login(name: String, password: String): NetworkResult<Usuario> {
        return try {
            val resp = api.login(LoginRequestDto(name, password))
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
        name: String,
        password: String,
        nombre: String,
        email: String
    ): NetworkResult<Usuario> {
        return try {
            val resp = api.register(RegisterRequestDto(name, password, nombre, email))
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

    suspend fun logout(): NetworkResult<Unit> {
        return try {
            api.logout()
            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            // Aunque falle el logout en servidor, limpiamos sesión en cliente
            NetworkResult.Success(Unit)
        }
    }
}