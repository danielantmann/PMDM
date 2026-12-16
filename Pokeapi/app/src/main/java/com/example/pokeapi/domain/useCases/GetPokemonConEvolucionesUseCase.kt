package com.example.pokeapi.domain.useCases

import com.example.pokeapi.data.repositories.PokemonRepository
import javax.inject.Inject

class GetPokemonConEvolucionesUseCase @Inject constructor(
    private val repo: PokemonRepository
) {
    suspend operator fun invoke(name: String) = repo.getPokemonConEvoluciones(name)
}