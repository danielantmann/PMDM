package com.example.apilista.data.modelo

import com.example.apilista.domain.model.Personaje
import com.google.gson.annotations.SerializedName

data class CharacterDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("species")
    val species: String,

    @SerializedName("status")
    val status: String,

    @SerializedName("image")
    val image: String
)

fun CharacterDto.toModel() = Personaje(
    id = id,
    nombre = name,
    especie = species,
    estado = status,
    imagen = image
)