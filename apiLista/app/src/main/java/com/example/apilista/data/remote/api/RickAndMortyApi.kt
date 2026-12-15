package com.example.apilista.data.remote.api

import com.example.apilista.data.commons.DataConstantes
import com.example.apilista.data.modelo.CharacterDto
import com.example.apilista.data.modelo.CharacterListResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface RickAndMortyApi {

    @GET(DataConstantes.CHARACTER)
    suspend fun getCharacters(): CharacterListResponse

    @GET(DataConstantes.CHARACTER_ID)
    suspend fun getCharacterById(@Path(DataConstantes.ID) id: Int): CharacterDto
}