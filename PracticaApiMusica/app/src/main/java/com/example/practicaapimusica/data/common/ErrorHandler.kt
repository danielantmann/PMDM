package com.example.practicaapimusica.data.common

object ErrorHandler {
    fun getErrorMessage(code: Int, defaultMessage: String = DataConstantes.DEFAULT_ERROR_MESSAGE): String {
        return when (code) {
            400 -> DataConstantes.ERROR_400
            401 -> DataConstantes.ERROR_401
            403 -> DataConstantes.ERROR_403
            404 -> DataConstantes.ERROR_404
            500 -> DataConstantes.ERROR_500
            else -> defaultMessage
        }
    }

    fun getNetworkErrorMessage(exception: Exception): String {
        return when {
            exception.message?.contains(DataConstantes.UNABLE_TO_RESOLVE_HOST) == true ->
                DataConstantes.ERROR_UNABLE_TO_RESOLVE_HOST
            exception.message?.contains(DataConstantes.TIMEOUT) == true ->
                DataConstantes.ERROR_TIMEOUT
            exception.message?.contains(DataConstantes.FAILED_CONNECTION) == true ->
                DataConstantes.ERROR_FAILED_CONNECTION
            else -> (DataConstantes.ERROR_RED + exception.message)
        }
    }
}