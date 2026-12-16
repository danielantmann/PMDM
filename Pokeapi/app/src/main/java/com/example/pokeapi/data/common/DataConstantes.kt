package com.example.pokeapi.data.common

object DataConstantes {
    // Endpoints de PokéAPI
    const val POKEMON = "pokemon"
    const val POKEMON_DETAIL = "pokemon/{name}"
    const val NAME = "name"
    const val LIMIT = "limit"

    // Errores HTTP
    const val ERROR_400 = "Solicitud incorrecta."
    const val ERROR_401 = "No autorizado."
    const val ERROR_403 = "Acceso denegado."
    const val ERROR_404 = "Pokémon no encontrado."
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

    // Logs
    const val TAG_REPO = "PokemonRepository"
    const val LOG_HTTP_ERROR = "HTTP error: %d - %s"
    const val LOG_NETWORK_ERROR = "Network error: %s"

    // Hilt Named
    const val POKEMON_API = "pokemonApi"
    const val TREINTA = 30
}