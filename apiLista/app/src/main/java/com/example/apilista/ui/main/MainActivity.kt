package com.example.apilista.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.apilista.domain.model.Personaje
import com.example.apilista.ui.common.DeviceConfiguration
import com.example.apilista.ui.common.currentDeviceConfiguration
import com.example.apilista.ui.theme.ApiListaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApiListaTheme {
                MainPantalla()
            }
        }
    }
}

/**
 * Wrapper con estado y efectos secundarios (state hoisting):
 * - Obtiene el ViewModel con Hilt
 * - Observa el StateFlow con collectAsStateWithLifecycle
 * - Gestiona Snackbar y limpieza de mensajes
 * - Pasa estado y callbacks "hacia abajo" a MainPantallaContent (UI pura)
 */
@Composable
fun MainPantalla(viewModel: MainViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Efecto secundario: mostrar error y limpiarlo
    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onClearMessages()
        }
    }

    // Efecto secundario: mostrar mensaje informativo y limpiarlo
    LaunchedEffect(state.mensaje) {
        state.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onClearMessages()
        }
    }

    MainPantallaContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onSelectPersona = viewModel::onSelectPersona,
        onBorrarSeleccionado = viewModel::onBorrarSeleccionado,
        onIdBuscar = viewModel::onIdBuscarChange,
        onBuscar = viewModel::onBuscarPorId,
        onNombreNuevo = viewModel::onNombreNuevo,
        onEspecieNueva = viewModel::onEspecieNueva,
        onAddPersonaje = viewModel::onAddPersonaje
    )
}

/**
 * UI pura (stateless). Recibe el estado completo como orquestador,
 * pero reparte a cada sección SOLO los campos que necesita.
 *
 * RESPONSIVE:
 * currentDeviceConfiguration() consulta WindowSizeClass (ancho/alto en dp).
 * Al girar el móvil, WindowSizeClass cambia -> se recomputa el when -> otro layout.
 *
 * - En Column: Modifier.weight(x) reparte ALTURA sobrante entre hijos.
 * - En Row:    Modifier.weight(x) reparte ANCHO sobrante entre hijos.
 * - Un hijo sin weight ocupa su altura/ancho intrínseco (wrap content).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPantallaContent(
    state: MainState,
    snackbarHostState: SnackbarHostState,
    onSelectPersona: (Int) -> Unit,
    onBorrarSeleccionado: () -> Unit,
    onIdBuscar: (String) -> Unit,
    onBuscar: () -> Unit,
    onNombreNuevo: (String) -> Unit,
    onEspecieNueva: (String) -> Unit,
    onAddPersonaje: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Rick and Morty", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Personajes y detalle",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        // El when decide la ESTRUCTURA según orientación/tamaño de ventana
        when (currentDeviceConfiguration()) {

            // ─────────────────────────────────────────────────────────────
            // PORTRAIT (móvil vertical)
            // Una Column vertical: Personajes (arriba) + Detalle (medio) + Formulario (abajo).
            //
            // ¿Por qué weight(1f) solo en Detalle?
            // - Personajes y Formulario no tienen weight -> altura intrínseca (wrap).
            // - Detalle tiene weight(1f) -> se queda con TODO el alto restante.
            //   Así el detalle se adapta a cualquier altura de pantalla sin scroll global.
            // ─────────────────────────────────────────────────────────────
            DeviceConfiguration.MOBILE_PORTRAIT -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SeccionPersonajes(
                    personajes = state.personajes,
                    personaSeleccionadaId = state.personaSeleccionadaId,
                    loading = state.loading,
                    error = state.error,
                    onSelectPersona = onSelectPersona,
                    onBorrarSeleccionado = onBorrarSeleccionado
                )
                SeccionDetalle(
                    detalle = state.detalle,
                    modifier = Modifier
                        .weight(1f)       // reparte la ALTURA sobrante
                        .fillMaxWidth()
                )
                FormularioBuscarYAdd(
                    idBuscar = state.idBuscar,
                    nombreNuevo = state.nombreNuevo,
                    especieNueva = state.especieNueva,
                    onIdBuscar = onIdBuscar,
                    onBuscar = onBuscar,
                    onNombreNuevo = onNombreNuevo,
                    onEspecieNueva = onEspecieNueva,
                    onAddPersonaje = onAddPersonaje,
                    compact = false           // formulario en vertical (2 filas + botón)
                )
            }

            // ─────────────────────────────────────────────────────────────
            // LANDSCAPE (móvil horizontal)
            // Column exterior:
            //   - Row(weight 1f) arriba: ocupa todo el alto menos el formulario.
            //       Dentro del Row:
            //         * Columna izquierda (weight 0.42f): Personajes -> 42% del ANCHO
            //         * Columna derecha   (weight 0.58f): Detalle   -> 58% del ANCHO
            //   - Formulario abajo a todo el ancho, compact=true.
            //
            // ¿Por qué compact=true abajo?
            // En landscape la pantalla tiene poco alto (~350-380dp). Si el formulario
            // fuera vertical (~240dp), al Row(weight 1f) le quedaría 0dp y Detalle desaparecería.
            // En modo compacto es una sola fila horizontal (~70dp) y deja sitio de sobra arriba.
            // ─────────────────────────────────────────────────────────────
            DeviceConfiguration.MOBILE_LANDSCAPE -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)           // reparte ALTURA: todo menos el formulario de abajo
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)    // reparte ANCHO dentro del Row
                            .fillMaxHeight()
                    ) {
                        SeccionPersonajes(
                            personajes = state.personajes,
                            personaSeleccionadaId = state.personaSeleccionadaId,
                            loading = state.loading,
                            error = state.error,
                            onSelectPersona = onSelectPersona,
                            onBorrarSeleccionado = onBorrarSeleccionado
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.58f)    // reparte ANCHO dentro del Row
                            .fillMaxHeight()
                    ) {
                        SeccionDetalle(
                            detalle = state.detalle,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                FormularioBuscarYAdd(
                    idBuscar = state.idBuscar,
                    nombreNuevo = state.nombreNuevo,
                    especieNueva = state.especieNueva,
                    onIdBuscar = onIdBuscar,
                    onBuscar = onBuscar,
                    onNombreNuevo = onNombreNuevo,
                    onEspecieNueva = onEspecieNueva,
                    onAddPersonaje = onAddPersonaje,
                    modifier = Modifier.fillMaxWidth(),
                    compact = true            // una sola fila horizontal (~70dp)
                )
            }

            // ─────────────────────────────────────────────────────────────
            // TABLET / DESKTOP (fallback): misma estructura que landscape
            // ─────────────────────────────────────────────────────────────
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                    ) {
                        SeccionPersonajes(
                            personajes = state.personajes,
                            personaSeleccionadaId = state.personaSeleccionadaId,
                            loading = state.loading,
                            error = state.error,
                            onSelectPersona = onSelectPersona,
                            onBorrarSeleccionado = onBorrarSeleccionado
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                    ) {
                        SeccionDetalle(
                            detalle = state.detalle,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                FormularioBuscarYAdd(
                    idBuscar = state.idBuscar,
                    nombreNuevo = state.nombreNuevo,
                    especieNueva = state.especieNueva,
                    onIdBuscar = onIdBuscar,
                    onBuscar = onBuscar,
                    onNombreNuevo = onNombreNuevo,
                    onEspecieNueva = onEspecieNueva,
                    onAddPersonaje = onAddPersonaje,
                    modifier = Modifier.fillMaxWidth(),
                    compact = true
                )
            }
        }
    }
}

/**
 * Sección superior: cabecera "Personajes" + botón Borrar + LazyRow de tarjetas.
 * Recibe SOLO los datos que pinta y los callbacks que dispara.
 */
@Composable
fun SeccionPersonajes(
    personajes: List<Personaje>,
    personaSeleccionadaId: Int?,
    loading: Boolean,
    error: String?,
    onSelectPersona: (Int) -> Unit,
    onBorrarSeleccionado: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Personajes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onBorrarSeleccionado,
                    enabled = personaSeleccionadaId != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Borrar personaje", style = MaterialTheme.typography.labelMedium)
                }
            }

            when {
                loading && personajes.isEmpty() -> Box(Modifier.fillMaxWidth(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                error != null && personajes.isEmpty() -> Text(error)
                else -> LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(personajes, key = { it.id }) { p ->
                        PersonaItemCard(
                            persona = p,
                            isSelected = p.id == personaSeleccionadaId,
                            onClick = { onSelectPersona(p.id) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tarjeta individual de personaje. Composable hoja: solo datos + onClick.
 */
@Composable
fun PersonaItemCard(
    persona: Personaje,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val iniciales = persona.nombre.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "?" }

    Card(
        modifier = Modifier.width(96.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier.size(38.dp).background(
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iniciales,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Text(
                persona.nombre,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                "ID ${persona.id}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Sección central/izquierda: detalle del personaje seleccionado.
 * Recibe solo `detalle: Personaje?`.
 *
 * Importante para que no colapse:
 * - OutlinedCard usa el `modifier` que le pasa el padre (que puede traer weight/fill).
 * - Column interna: fillMaxSize().
 * - LazyColumn interna: weight(1f) para tener altura real dentro de la Column.
 */
@Composable
fun SeccionDetalle(
    detalle: Personaje?,
    modifier: Modifier = Modifier
) {
    OutlinedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = detalle?.let { "Detalle de ${it.nombre}" } ?: "Detalle",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (detalle != null) "1 personaje" else "0",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (detalle == null) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Selecciona un personaje o busca por ID",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AsyncImage(
                                    model = detalle.imagen,
                                    contentDescription = detalle.nombre,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        detalle.nombre,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(detalle.especie, style = MaterialTheme.typography.bodySmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                detalle.estado,
                                                Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                "ID ${detalle.id}",
                                                Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Formulario de búsqueda por ID + añadir personaje.
 *
 * - compact = false (portrait): dos bloques verticales con título y filas.
 * - compact = true  (landscape/tablet): TODO en una sola Row para consumir poco alto.
 */
@Composable
fun FormularioBuscarYAdd(
    idBuscar: String,
    nombreNuevo: String,
    especieNueva: String,
    onIdBuscar: (String) -> Unit,
    onBuscar: () -> Unit,
    onNombreNuevo: (String) -> Unit,
    onEspecieNueva: (String) -> Unit,
    onAddPersonaje: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    OutlinedCard(modifier = modifier) {
        if (compact) {
            // Versión compacta: 1 fila, ~70dp de alto
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = idBuscar,
                    onValueChange = onIdBuscar,
                    label = { Text("ID") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
                Button(
                    onClick = onBuscar,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Search, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Buscar")
                }
                OutlinedTextField(
                    value = nombreNuevo,
                    onValueChange = onNombreNuevo,
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = especieNueva,
                    onValueChange = onEspecieNueva,
                    label = { Text("Especie") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onAddPersonaje,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Add, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Añadir")
                }
            }
        } else {
            // Versión vertical: dos bloques con título
            Column(
                Modifier.fillMaxWidth().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Buscar por ID",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = idBuscar,
                        onValueChange = onIdBuscar,
                        label = { Text("ID") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onBuscar,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Icon(Icons.Default.Search, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Buscar")
                    }
                }

                Text(
                    "Añadir personaje",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = nombreNuevo,
                        onValueChange = onNombreNuevo,
                        label = { Text("Nombre") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = especieNueva,
                        onValueChange = onEspecieNueva,
                        label = { Text("Especie") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onAddPersonaje,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Añadir personaje")
                }
            }
        }
    }
}

/**
 * Contenido interactivo reutilizable para previews.
 * Simula el estado con mutableStateOf y pasa los mismos callbacks que en producción.
 */
@Composable
fun RickMortyPreviewContent() {
    var state by remember {
        mutableStateOf(
            MainState(
                personajes = listOf(
                    Personaje(1, "Rick Sanchez", "Human", "Alive", "https://rickandmortyapi.com/api/character/avatar/1.jpeg"),
                    Personaje(2, "Morty Smith", "Human", "Alive", "https://rickandmortyapi.com/api/character/avatar/2.jpeg"),
                    Personaje(3, "Summer Smith", "Human", "Alive", "https://rickandmortyapi.com/api/character/avatar/3.jpeg")
                ),
                personaSeleccionadaId = 1,
                detalle = Personaje(1, "Rick Sanchez", "Human", "Alive", "https://rickandmortyapi.com/api/character/avatar/1.jpeg")
            )
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }

    ApiListaTheme {
        MainPantallaContent(
            state = state,
            snackbarHostState = snackbarHostState,
            onSelectPersona = { id ->
                state = state.copy(
                    personaSeleccionadaId = id,
                    detalle = state.personajes.firstOrNull { it.id == id },
                    error = null,
                    mensaje = null
                )
            },
            onBorrarSeleccionado = {
                val id = state.personaSeleccionadaId ?: return@MainPantallaContent
                val nuevos = state.personajes.filterNot { it.id == id }
                state = state.copy(
                    personajes = nuevos,
                    personaSeleccionadaId = nuevos.firstOrNull()?.id,
                    detalle = nuevos.firstOrNull(),
                    mensaje = "Personaje eliminado"
                )
            },
            onIdBuscar = { state = state.copy(idBuscar = it) },
            onBuscar = {
                val id = state.idBuscar.toIntOrNull()
                val p = state.personajes.firstOrNull { it.id == id }
                if (p != null) {
                    state = state.copy(detalle = p, personaSeleccionadaId = p.id)
                } else {
                    state = state.copy(error = "Personaje no encontrado")
                }
            },
            onNombreNuevo = { state = state.copy(nombreNuevo = it) },
            onEspecieNueva = { state = state.copy(especieNueva = it) },
            onAddPersonaje = {
                if (state.nombreNuevo.isBlank()) {
                    state = state.copy(error = "Nombre obligatorio")
                } else {
                    val nuevo = Personaje(
                        id = (state.personajes.maxOfOrNull { it.id } ?: 0) + 1,
                        nombre = state.nombreNuevo.trim(),
                        especie = state.especieNueva,
                        estado = "Alive",
                        imagen = "https://rickandmortyapi.com/api/character/avatar/1.jpeg"
                    )
                    state = state.copy(
                        personajes = state.personajes + nuevo,
                        personaSeleccionadaId = nuevo.id,
                        detalle = nuevo,
                        nombreNuevo = "",
                        mensaje = "Personaje añadido"
                    )
                }
            }
        )
    }
}

// Preview vertical (móvil portrait)
@Preview(
    showBackground = true,
    name = "Preview Portrait"
)
@Composable
fun RickMortyPortraitPreview() {
    RickMortyPreviewContent()
}

// Preview horizontal: widthDp >= 600 y heightDp < 480 fuerza MOBILE_LANDSCAPE
@Preview(
    showBackground = true,
    name = "Preview Landscape",
    widthDp = 800,
    heightDp = 380
)
@Composable
fun RickMortyLandscapePreview() {
    RickMortyPreviewContent()
}