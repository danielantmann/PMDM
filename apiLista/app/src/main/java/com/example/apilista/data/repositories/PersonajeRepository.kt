package com.example.apilista.data.repositories

import android.util.Log
import com.example.apilista.data.commons.DataConstantes
import com.example.apilista.data.commons.ErrorHandler
import com.example.apilista.data.commons.NetworkResult
import com.example.apilista.data.modelo.toModel
import com.example.apilista.data.remote.api.RickAndMortyApi
import com.example.apilista.domain.model.Personaje
import retrofit2.HttpException
import javax.inject.Inject

class PersonajeRepository @Inject constructor(
    private val api: RickAndMortyApi
) {
    suspend fun getPersonajes(): NetworkResult<List<Personaje>> = try {
        NetworkResult.Success(api.getCharacters().results.map { it.toModel() })
    } catch (e: HttpException) {
        Log.d(DataConstantes.TAG_REPO, String.format(DataConstantes.LOG_HTTP_ERROR, e.code(), e.message()))
        NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
    } catch (e: Exception) {
        Log.d(DataConstantes.TAG_REPO, String.format(DataConstantes.LOG_NETWORK_ERROR, e.localizedMessage))
        NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
    }

    suspend fun getPersonajeById(id: Int): NetworkResult<Personaje> = try {
        NetworkResult.Success(api.getCharacterById(id).toModel())
    } catch (e: HttpException) {
        NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
    } catch (e: Exception) {
        NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
    }

    suspend fun deletePersonaje(id: Int): NetworkResult<Unit> {
        return try {
            // No hay endpoint real, pero podrías simular:
            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        }
    }
}