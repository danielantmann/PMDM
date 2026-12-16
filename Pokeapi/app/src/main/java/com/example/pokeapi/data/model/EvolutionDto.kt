package com.example.pokeapi.data.model

import com.example.pokeapi.domain.model.Pokemon
import com.google.gson.annotations.SerializedName

data class PokemonSpeciesDto(
    @SerializedName("evolution_chain") val evolutionChain: ApiResourceUrlDto
)

data class ApiResourceUrlDto(
    @SerializedName("url") val url: String
)

data class EvolutionChainDto(
    @SerializedName("id") val id: Int,
    @SerializedName("chain") val chain: EvolutionNodeDto
)

data class EvolutionNodeDto(
    @SerializedName("species") val species: NamedResourceDto,
    @SerializedName("evolves_to") val evolvesTo: List<EvolutionNodeDto> = emptyList()
)

/**
 * Aplana el árbol recursivo de evoluciones a una lista lineal de Pokemon.
 */
fun EvolutionNodeDto.flatten(): List<Pokemon> {
    val actual = species.toPokemonFromUrl()
    val hijos = evolvesTo.flatMap { it.flatten() }
    return listOf(actual) + hijos
}

fun NamedResourceDto.toPokemonFromUrl(): Pokemon {
    val id = url.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: 0
    return Pokemon(
        id = id,
        nombre = name.replaceFirstChar { it.uppercase() },
        imagenUrl = urlOficialArtwork(id)
    )
}