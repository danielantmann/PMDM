package com.example.pokeapi.data.repositories

import com.example.pokeapi.data.common.DataConstantes
import com.example.pokeapi.data.common.ErrorHandler
import com.example.pokeapi.data.common.NetworkResult
import com.example.pokeapi.data.model.flatten
import com.example.pokeapi.data.model.toModel
import com.example.pokeapi.data.remote.api.PokemonApi
import com.example.pokeapi.domain.model.Pokemon
import com.example.pokeapi.domain.model.PokemonDetalle
import retrofit2.HttpException
import javax.inject.Inject

class PokemonRepository @Inject constructor(
    private val api: PokemonApi
) {

    suspend fun getPokemons(limit: Int = 20, offset: Int = 0): NetworkResult<List<Pokemon>> = try {
        val response = api.getPokemons(limit, offset)
        NetworkResult.Success(response.results.map { it.toModel() })
    } catch (e: HttpException) {
        NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
    } catch (e: Exception) {
        NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
    }

    /**
     * Cadena de 3 llamadas:
     * 1) pokemon/{name} -> detalle (tipos, habilidades, stats, species)
     * 2) pokemon-species/{speciesName} -> evolution_chain.url -> id cadena
     * 3) evolution-chain/{id} -> árbol de evoluciones -> flatten a List<Pokemon>
     */
    suspend fun getPokemonConEvoluciones(name: String): NetworkResult<Pair<PokemonDetalle, List<Pokemon>>> = try {
        val detalleDto = api.getPokemonDetalle(name.lowercase())
        val speciesName = detalleDto.species.name
        val speciesDto = api.getSpecies(speciesName)
        val chainId = speciesDto.evolutionChain.url.trimEnd('/').substringAfterLast('/').toIntOrNull()
        val evoluciones = if (chainId != null) {
            api.getEvolutionChain(chainId).chain.flatten()
        } else emptyList()

        NetworkResult.Success(detalleDto.toModel(evoluciones) to evoluciones)
    } catch (e: HttpException) {
        NetworkResult.Error(ErrorHandler.getErrorMessage(e.code()))
    } catch (e: Exception) {
        NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
    }
}