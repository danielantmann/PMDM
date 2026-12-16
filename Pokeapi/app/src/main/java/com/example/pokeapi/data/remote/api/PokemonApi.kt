package com.example.pokeapi.data.remote.api

import com.example.pokeapi.data.model.EvolutionChainDto
import com.example.pokeapi.data.model.PokemonDetailDto
import com.example.pokeapi.data.model.PokemonListResponse
import com.example.pokeapi.data.model.PokemonSpeciesDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokemonApi {

    @GET("pokemon")
    suspend fun getPokemons(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): PokemonListResponse

    @GET("pokemon/{name}")
    suspend fun getPokemonDetalle(@Path("name") name: String): PokemonDetailDto

    @GET("pokemon-species/{name}")
    suspend fun getSpecies(@Path("name") name: String): PokemonSpeciesDto

    @GET("evolution-chain/{id}")
    suspend fun getEvolutionChain(@Path("id") id: Int): EvolutionChainDto
}