package com.example.practicaexdocker.data.repositories

import com.example.practicaexdocker.data.common.DataConstantes
import com.example.practicaexdocker.data.common.ErrorHandler
import com.example.practicaexdocker.data.common.NetworkResult
import com.example.practicaexdocker.data.model.toDto
import com.example.practicaexdocker.data.remote.api.ApiService
import com.example.practicaexdocker.domain.model.Cosa
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class CosasRepository @Inject constructor(
    @Named("cosas") private val api: ApiService
) {

    suspend fun getCosas(): NetworkResult<List<Cosa>> {
        return try {
            NetworkResult.Success(api.getCosas().map { it.toDomain() })
        } catch (e: HttpException) {
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        } catch (e: IOException) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: DataConstantes.DEFAULT_ERROR_MESSAGE)
        }
    }

    suspend fun createCosa(cosa: Cosa): NetworkResult<Cosa> {
        return try {
            NetworkResult.Success(api.createCosa(cosa.toDto()).toDomain())
        } catch (e: HttpException) {
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        } catch (e: IOException) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: DataConstantes.DEFAULT_ERROR_MESSAGE)
        }
    }

    suspend fun updateCosa(cosa: Cosa): NetworkResult<Cosa> {
        return try {
            NetworkResult.Success(api.updateCosa(cosa.id, cosa.toDto()).toDomain())
        } catch (e: HttpException) {
            NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
        } catch (e: IOException) {
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: DataConstantes.DEFAULT_ERROR_MESSAGE)
        }
    }

    suspend fun deleteCosa(id: Int): NetworkResult<Unit> {
        return try {
            val resp = api.deleteCosa(id)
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