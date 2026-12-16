package com.example.pokeapi.data.model

import com.example.pokeapi.domain.model.Pokemon
import com.google.gson.annotations.SerializedName

data class PokemonListResponse(
    @SerializedName("count") val count: Int,
    @SerializedName("results") val results: List<PokemonListItemDto>
)

data class PokemonListItemDto(
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String
)

fun PokemonListItemDto.toModel(): Pokemon {
    val id = url.trimEnd('/').substringAfterLast('/').toIntOrNull() ?: 0
    return Pokemon(
        id = id,
        nombre = name.replaceFirstChar { it.uppercase() },
        imagenUrl = urlOficialArtwork(id)
    )
}

fun urlOficialArtwork(id: Int): String =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"