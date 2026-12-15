package com.example.apilista.data.commons

object DataConstantes {
    // Endpoints Rick and Morty
    const val CHARACTER = "character"
    const val CHARACTER_ID = "character/{id}"
    const val ID = "id"

    // Errores
    const val ERROR_400 = "Solicitud incorrecta."
    const val ERROR_401 = "No autorizado."
    const val ERROR_403 = "Acceso denegado."
    const val ERROR_404 = "Personaje no encontrado."
    const val ERROR_500 = "Error interno del servidor."
    const val DEFAULT_ERROR_MESSAGE = "Ocurrió un error. Intenta nuevamente."

    const val UNABLE_TO_RESOLVE_HOST = "Unable to resolve host"
    const val ERROR_UNABLE_TO_RESOLVE_HOST = "Sin conexión a internet."
    const val TIMEOUT = "timeout"
    const val ERROR_TIMEOUT = "Tiempo de espera agotado."
    const val FAILED_CONNECTION = "Failed to connect"
    const val ERROR_FAILED_CONNECTION = "No se pudo conectar al servidor."
    const val ERROR_RED = "Error de red: "

    // Logs
    const val TAG_REPO = "PersonajeRepository"
    const val LOG_HTTP_ERROR = "HTTP error: %d - %s"
    const val LOG_NETWORK_ERROR = "Network error: %s"

    // Hilt Named
    const val RICK_MORTY_API = "rickMorty"
    const val TREINTA = 30
}