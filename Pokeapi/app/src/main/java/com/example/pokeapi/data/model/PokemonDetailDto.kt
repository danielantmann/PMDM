package com.example.pokeapi.data.model

import com.example.pokeapi.domain.model.Habilidad
import com.example.pokeapi.domain.model.PokemonDetalle
import com.example.pokeapi.domain.model.Stat
import com.example.pokeapi.domain.model.Tipo
import com.google.gson.annotations.SerializedName

data class PokemonDetailDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("sprites") val sprites: SpritesDto,
    @SerializedName("types") val types: List<TypeSlotDto>,
    @SerializedName("abilities") val abilities: List<AbilitySlotDto>,
    @SerializedName("stats") val stats: List<StatSlotDto>,
    @SerializedName("species") val species: NamedResourceDto
)

data class SpritesDto(
    @SerializedName("front_default") val frontDefault: String?
)

data class TypeSlotDto(
    @SerializedName("type") val type: NamedResourceDto
)

data class AbilitySlotDto(
    @SerializedName("ability") val ability: NamedResourceDto
)

data class StatSlotDto(
    @SerializedName("base_stat") val baseStat: Int,
    @SerializedName("stat") val stat: NamedResourceDto
)

data class NamedResourceDto(
    @SerializedName("name") val name: String,
    @SerializedName("url") val url: String = ""
)

fun PokemonDetailDto.toModel(evoluciones: List<com.example.pokeapi.domain.model.Pokemon> = emptyList()) =
    PokemonDetalle(
        id = id,
        nombre = name.replaceFirstChar { it.uppercase() },
        imagenUrl = sprites.frontDefault ?: urlOficialArtwork(id),
        tipos = types.map { Tipo(it.type.name.replaceFirstChar { c -> c.uppercase() }) },
        habilidades = abilities.map { Habilidad(it.ability.name.replaceFirstChar { c -> c.uppercase() }) },
        stats = stats.map { Stat(it.stat.name.replaceFirstChar { c -> c.uppercase() }, it.baseStat) }
    )