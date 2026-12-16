package com.example.pokeapi.domain.useCases

import com.example.pokeapi.data.repositories.PokemonRepository
import javax.inject.Inject

class GetPokemonsUseCase @Inject constructor(
    private val repo: PokemonRepository
) {
    suspend operator fun invoke(limit: Int = 20, offset: Int = 0) =
        repo.getPokemons(limit, offset)
}