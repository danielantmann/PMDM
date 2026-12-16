package com.example.pokeapi.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pokeapi.domain.model.Habilidad
import com.example.pokeapi.domain.model.Pokemon
import com.example.pokeapi.domain.model.PokemonDetalle
import com.example.pokeapi.domain.model.Stat
import com.example.pokeapi.domain.model.Tipo
import com.example.pokeapi.ui.common.DeviceConfiguration
import com.example.pokeapi.ui.common.currentDeviceConfiguration
import com.example.pokeapi.ui.components.Buscador
import com.example.pokeapi.ui.components.PokemonLista
import com.example.pokeapi.ui.components.SeccionDetalle
import com.example.pokeapi.ui.theme.Dimens
import com.example.pokeapi.ui.theme.PokeapiTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PokeapiTheme {
                MainPantalla()
            }
        }
    }
}

@Composable
fun MainPantalla(viewModel: MainViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    MainPantallaContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onSelectPokemon = viewModel::onSelectPokemon,
        onTextoBusquedaChange = viewModel::onTextoBusquedaChange,
        onBuscar = viewModel::onBuscar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPantallaContent(
    state: MainState,
    snackbarHostState: SnackbarHostState,
    onSelectPokemon: (Int, String) -> Unit,
    onTextoBusquedaChange: (String) -> Unit,
    onBuscar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Pokédex",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(Dimens.spacingSmall))
                        Column {
                            Text("Pokédex", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Lista, evoluciones y detalle",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->

        if (currentDeviceConfiguration() == DeviceConfiguration.MOBILE_PORTRAIT) {

            // ───── PORTRAIT ─────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(Dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
            ) {
                PokemonLista(
                    titulo = "Pokémon",
                    items = state.pokemons,
                    seleccionadoId = state.seleccionadoId,
                    onSelect = { onSelectPokemon(it.id, it.nombre) },
                    horizontal = true,
                    scrollToSelected = true
                )

                PokemonLista(
                    titulo = "Evoluciones",
                    items = state.evoluciones,
                    seleccionadoId = state.seleccionadoId,
                    onSelect = { onSelectPokemon(it.id, it.nombre) },
                    horizontal = true
                )

                SeccionDetalle(
                    detalle = state.detalle,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                Buscador(
                    textoBusqueda = state.textoBusqueda,
                    onTextoBusquedaChange = onTextoBusquedaChange,
                    onBuscar = onBuscar,
                    modifier = Modifier.fillMaxWidth()
                )
            }

        } else {

            // ───── LANDSCAPE (y fallback tablet) ─────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(Dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
                ) {
                    PokemonLista(
                        titulo = "Pokémon",
                        items = state.pokemons,
                        seleccionadoId = state.seleccionadoId,
                        onSelect = { onSelectPokemon(it.id, it.nombre) },
                        modifier = Modifier
                            .weight(0.25f)
                            .fillMaxHeight(),
                        horizontal = false,
                        scrollToSelected = true
                    )

                    PokemonLista(
                        titulo = "Evoluciones",
                        items = state.evoluciones,
                        seleccionadoId = state.seleccionadoId,
                        onSelect = { onSelectPokemon(it.id, it.nombre) },
                        modifier = Modifier
                            .weight(0.25f)
                            .fillMaxHeight(),
                        horizontal = false
                    )

                    SeccionDetalle(
                        detalle = state.detalle,
                        modifier = Modifier
                            .weight(0.50f)
                            .fillMaxHeight()
                    )
                }

                Buscador(
                    textoBusqueda = state.textoBusqueda,
                    onTextoBusquedaChange = onTextoBusquedaChange,
                    onBuscar = onBuscar,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Datos fake para los previews.
 */
private fun previewState() = MainState(
    pokemons = listOf(
        Pokemon(1, "Bulbasaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png"),
        Pokemon(4, "Charmander", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/4.png"),
        Pokemon(7, "Squirtle", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/7.png")
    ),
    seleccionadoId = 1,
    evoluciones = listOf(
        Pokemon(1, "Bulbasaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png"),
        Pokemon(2, "Ivysaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/2.png"),
        Pokemon(3, "Venusaur", "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/3.png")
    ),
    detalle = PokemonDetalle(
        id = 1,
        nombre = "Bulbasaur",
        imagenUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png",
        tipos = listOf(Tipo("Grass"), Tipo("Poison")),
        habilidades = listOf(Habilidad("Overgrow"), Habilidad("Chlorophyll")),
        stats = listOf(Stat("Hp", 45), Stat("Attack", 49), Stat("Defense", 49), Stat("Speed", 45))
    )
)

@Composable
private fun MainPantallaPreviewContent() {
    PokeapiTheme {
        MainPantallaContent(
            state = previewState(),
            snackbarHostState = remember { SnackbarHostState() },
            onSelectPokemon = { _, _ -> },
            onTextoBusquedaChange = {},
            onBuscar = {}
        )
    }
}

@Preview(
    showBackground = true,
    name = "Preview Portrait"
)
@Composable
fun MainPortraitPreview() {
    MainPantallaPreviewContent()
}

@Preview(
    showBackground = true,
    name = "Preview Landscape",
    widthDp = 800,
    heightDp = 380
)
@Composable
fun MainLandscapePreview() {
    MainPantallaPreviewContent()
}