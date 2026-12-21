package com.example.practicaapimusica.data.repositories

import com.example.practicaapimusica.data.common.DataConstantes
import com.example.practicaapimusica.data.common.ErrorHandler
import com.example.practicaapimusica.data.common.NetworkResult
import com.example.practicaapimusica.data.model.toRequestDto
import com.example.practicaapimusica.data.remote.api.ApiService
import com.example.practicaapimusica.domain.model.Cancion
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class MusicaRepository @Inject constructor(
    @Named("musica") private val api: ApiService
) {

    suspend fun getMusica(): NetworkResult<List<Cancion>> {
        return try {
            val lista = api.getMusica().map { it.toDomain() }
            NetworkResult.Success(lista)
        } catch (e: HttpException) {
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        } catch (e: IOException) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: DataConstantes.DEFAULT_ERROR_MESSAGE)
        }
    }

    suspend fun getMisCanciones(): NetworkResult<List<Cancion>> {
        return try {
            val lista = api.getMisCanciones().map { it.toDomain() }
            NetworkResult.Success(lista)
        } catch (e: HttpException) {
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        } catch (e: IOException) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: DataConstantes.DEFAULT_ERROR_MESSAGE)
        }
    }

    suspend fun createCancion(cancion: Cancion): NetworkResult<Cancion> {
        return try {
            val creada = api.createCancion(cancion.toRequestDto()).toDomain()
            NetworkResult.Success(creada)
        } catch (e: HttpException) {
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        } catch (e: IOException) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: DataConstantes.DEFAULT_ERROR_MESSAGE)
        }
    }

    suspend fun updateCancion(cancion: Cancion): NetworkResult<Cancion> {
        return try {
            val actualizada = api.updateCancion(cancion.id, cancion.toRequestDto()).toDomain()
            NetworkResult.Success(actualizada)
        } catch (e: HttpException) {
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        } catch (e: IOException) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: DataConstantes.DEFAULT_ERROR_MESSAGE)
        }
    }

    suspend fun deleteCancion(id: Int): NetworkResult<Unit> {
        return try {
            val resp = api.deleteCancion(id)
            if (resp.isSuccessful) {
                NetworkResult.Success(Unit)
            } else {
                NetworkResult.Error(ErrorHandler.getErrorMessage(resp.code()))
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