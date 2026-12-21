package com.example.practicaapimusica.data.common

object DataConstantes {
    // Endpoints relativos (la base está en BuildConfig.MUSIC_URL)
    const val LOGIN = "auth/login"
    const val REGISTER = "auth/register"
    const val LOGOUT = "auth/logout"

    const val MUSICA = "rest/musica"
    const val MUSICA_MIAS = "rest/musica/mias"
    const val CANCION_DETAIL = "rest/musica/{id}"
    const val GENEROS = "rest/generos"

    // Parámetros
    const val ID = "id"

    // Errores HTTP
    const val ERROR_400 = "Solicitud incorrecta."
    const val ERROR_401 = "No autorizado. Inicia sesión."
    const val ERROR_403 = "Acceso denegado."
    const val ERROR_404 = "Recurso no encontrado."
    const val ERROR_500 = "Error interno del servidor."
    const val DEFAULT_ERROR_MESSAGE = "Ocurrió un error. Intenta nuevamente."

    // Errores de red
    const val UNABLE_TO_RESOLVE_HOST = "Unable to resolve host"
    const val ERROR_UNABLE_TO_RESOLVE_HOST = "Sin conexión a internet."
    const val TIMEOUT = "timeout"
    const val ERROR_TIMEOUT = "Tiempo de espera agotado."
    const val FAILED_CONNECTION = "Failed to connect"
    const val ERROR_FAILED_CONNECTION = "No se pudo conectar al servidor."
    const val ERROR_RED = "Error de red: "

    // Errores lógicos
    const val ERROR_CREDENCIALES = "Usuario o contraseña incorrectos."
    const val ERROR_REGISTRO = "No se pudo registrar el usuario."

    // Logs
    const val TAG_REPO = "MusicaRepository"
    const val LOG_HTTP_ERROR = "HTTP error: %d - %s"
    const val LOG_NETWORK_ERROR = "Network error: %s"
}