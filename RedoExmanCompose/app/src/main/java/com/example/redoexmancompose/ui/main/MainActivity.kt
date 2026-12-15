package com.example.redoexmancompose.ui.main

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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.redoexmancompose.di.AppModule
import com.example.redoexmancompose.domain.model.Libro
import com.example.redoexmancompose.domain.model.Persona
import com.example.redoexmancompose.ui.theme.RedoExmanComposeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RedoExmanComposeTheme {
                MainPantalla()
            }
        }
    }
}

@Composable
fun MainPantalla(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel(
        factory = MainViewModelFactory(
            cargarPersonasUseCase = AppModule.cargarPersonasUseCase,
            addLibroUseCase = AppModule.addLibroUseCase,
            deleteLibroUseCase = AppModule.deleteLibroUseCase,
            deletePersonaUseCase = AppModule.deletePersonaUseCase
        )
    )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    MainPantallaContent(
        state = state,
        onSelectPersona = viewModel::onSelectPersona,
        onSelectLibro = viewModel::onSelectLibro,
        onChangeNuevoLibro = viewModel::onChangeNuevoLibro,
        onAddLibro = viewModel::onAddLibro,
        onToggleLeidoLibro = viewModel::onToggleLeidoLibro,
        onDeleteLibro = viewModel::onDeleteLibro,
        onDeletePersona = viewModel::onDeletePersona,
        onClearMessages = viewModel::clearMessages,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPantallaContent(
    state: MainState,
    onSelectPersona: (Long) -> Unit,
    onSelectLibro: (Long) -> Unit,
    onChangeNuevoLibro: (Libro) -> Unit,
    onAddLibro: () -> Unit,
    onToggleLeidoLibro: (Libro) -> Unit,
    onDeleteLibro: (Long) -> Unit,
    onDeletePersona: () -> Unit,
    onClearMessages: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val personaSeleccionada = state.personas.find { it.id == state.personaSeleccionadaId }
    val librosDeSeleccionada = personaSeleccionada?.libros ?: emptyList()

    LaunchedEffect(state.error) {
        val msg = state.error
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearMessages()
        }
    }

    LaunchedEffect(state.mensaje) {
        val msg = state.mensaje
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onClearMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Mi biblioteca", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Personas y colecciones",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SeccionPersonas(
                personas = state.personas,
                personaSeleccionadaId = state.personaSeleccionadaId,
                onSelectPersona = onSelectPersona,
                onDeletePersona = onDeletePersona
            )

            SeccionLibrosPersona(
                personaSeleccionada = personaSeleccionada,
                libros = librosDeSeleccionada,
                libroSeleccionadoId = state.libroSeleccionadoId,
                onSelectLibro = onSelectLibro,
                onToggleLeidoLibro = onToggleLeidoLibro,
                onDeleteLibro = onDeleteLibro,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            FormularioAnadirLibro(
                libroForm = state.nuevoLibro,
                personaSeleccionadaNombre = personaSeleccionada?.nombre,
                onChangeLibro = onChangeNuevoLibro,
                onAddLibro = onAddLibro,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SeccionPersonas(
    personas: List<Persona>,
    personaSeleccionadaId: Long?,
    onSelectPersona: (Long) -> Unit,
    onDeletePersona: () -> Unit,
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
                    Text(
                        text = "Personas",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onDeletePersona,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Borrar persona", style = MaterialTheme.typography.labelMedium)
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items = personas, key = { it.id }) { persona ->
                    PersonaItemCard(
                        persona = persona,
                        isSelected = persona.id == personaSeleccionadaId,
                        onClick = { onSelectPersona(persona.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun PersonaItemCard(
    persona: Persona,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val iniciales = persona.nombre.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

    Card(
        modifier = Modifier
            .width(96.dp)
            .clickable { onClick() },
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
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
                text = persona.nombre,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )

            Text(
                text = "${persona.libros.size} libros",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SeccionLibrosPersona(
    personaSeleccionada: Persona?,
    libros: List<Libro>,
    libroSeleccionadoId: Long?,
    onSelectLibro: (Long) -> Unit,
    onToggleLeidoLibro: (Libro) -> Unit,
    onDeleteLibro: (Long) -> Unit,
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
                    text = personaSeleccionada?.let { "Libros de ${it.nombre}" } ?: "Libros",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "${libros.size} libros",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (libros.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay libros",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(items = libros, key = { it.id }) { libro ->
                        LibroItemCard(
                            libro = libro,
                            isSelected = libro.id == libroSeleccionadoId,
                            onSelect = { onSelectLibro(libro.id) },
                            onToggleLeido = { onToggleLeidoLibro(libro) },
                            onDelete = { onDeleteLibro(libro.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LibroItemCard(
    libro: Libro,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onToggleLeido: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = libro.titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = libro.autor,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (libro.isLeido) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (libro.isLeido) "Leído" else "No leído",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = libro.genero,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (isSelected) {
                IconButton(onClick = onToggleLeido) {
                    Icon(
                        imageVector = if (libro.isLeido) Icons.Default.CheckCircle
                        else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Cambiar estado leído",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Borrar libro",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun FormularioAnadirLibro(
    libroForm: Libro,
    personaSeleccionadaNombre: String?,
    onChangeLibro: (Libro) -> Unit,
    onAddLibro: () -> Unit,
    modifier: Modifier = Modifier
) {
    val generos = listOf("Fantasía", "Ciencia ficción", "Aventura")

    OutlinedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = personaSeleccionadaNombre?.let { "Añadir libro a $it" } ?: "Añadir libro",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = libroForm.titulo,
                    onValueChange = { onChangeLibro(libroForm.copy(titulo = it)) },
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = libroForm.autor,
                    onValueChange = { onChangeLibro(libroForm.copy(autor = it)) },
                    label = { Text("Autor") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = libroForm.isLeido,
                    onCheckedChange = { onChangeLibro(libroForm.copy(isLeido = it)) },
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = "¿Lo has leído?",
                    style = MaterialTheme.typography.labelSmall,
                    softWrap = false
                )

                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Género:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    softWrap = false
                )

                generos.forEach { genero ->
                    val etiquetaCorta = if (genero == "Ciencia ficción") "Ciencia fic." else genero
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { onChangeLibro(libroForm.copy(genero = genero)) }
                            .padding(start = 2.dp)
                    ) {
                        RadioButton(
                            selected = libroForm.genero == genero,
                            onClick = { onChangeLibro(libroForm.copy(genero = genero)) },
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = etiquetaCorta,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = MaterialTheme.typography.labelSmall.fontSize * 0.9f
                            ),
                            softWrap = false
                        )
                    }
                }
            }

            Button(
                onClick = onAddLibro,
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("Añadir libro")
            }
        }
    }
}

@Preview(showBackground = true, name = "Preview Interactivo Biblioteca")
@Composable
fun BibliotecaPreview() {
    var state by remember {
        mutableStateOf(
            MainState(
                personas = listOf(
                    Persona(
                        id = 1L,
                        nombre = "Lucía",
                        libros = listOf(
                            Libro(1L, "El nombre del viento", "Patrick Rothfuss", true, "Fantasía"),
                            Libro(2L, "Dune", "Frank Herbert", false, "Ciencia ficción")
                        )
                    ),
                    Persona(
                        id = 2L,
                        nombre = "Marcos",
                        libros = listOf(
                            Libro(3L, "1984", "George Orwell", true, "Ciencia ficción")
                        )
                    ),
                    Persona(id = 3L, nombre = "Daniel", libros = emptyList())
                ),
                personaSeleccionadaId = 1L,
                libroSeleccionadoId = null
            )
        )
    }

    RedoExmanComposeTheme {
        MainPantallaContent(
            state = state,
            onSelectPersona = { id ->
                state = state.copy(
                    personaSeleccionadaId = id,
                    libroSeleccionadoId = null,
                    error = null,
                    mensaje = null
                )
            },
            onSelectLibro = { id ->
                state = state.copy(
                    libroSeleccionadoId = if (state.libroSeleccionadoId == id) null else id,
                    error = null,
                    mensaje = null
                )
            },
            onChangeNuevoLibro = { libro ->
                state = state.copy(nuevoLibro = libro, error = null, mensaje = null)
            },
            onAddLibro = {
                val pId = state.personaSeleccionadaId ?: return@MainPantallaContent
                val form = state.nuevoLibro
                if (form.titulo.isNotBlank() && form.autor.isNotBlank()) {
                    val nuevo = form.copy(id = (form.titulo.hashCode() + state.personas.sumOf { it.libros.size }).toLong())
                    state = state.copy(
                        personas = state.personas.map { p ->
                            if (p.id == pId) p.copy(libros = p.libros + nuevo) else p
                        },
                        nuevoLibro = Libro(genero = form.genero),
                        mensaje = "Libro añadido"
                    )
                } else {
                    state = state.copy(error = "Completa título y autor")
                }
            },
            onToggleLeidoLibro = { libro ->
                val pId = state.personaSeleccionadaId ?: return@MainPantallaContent
                state = state.copy(
                    personas = state.personas.map { p ->
                        if (p.id == pId) {
                            p.copy(libros = p.libros.map { l ->
                                if (l.id == libro.id) l.copy(isLeido = !l.isLeido) else l
                            })
                        } else p
                    }
                )
            },
            onDeleteLibro = { libroId ->
                val pId = state.personaSeleccionadaId ?: return@MainPantallaContent
                state = state.copy(
                    personas = state.personas.map { p ->
                        if (p.id == pId) {
                            p.copy(libros = p.libros.filterNot { it.id == libroId })
                        } else p
                    },
                    libroSeleccionadoId = null,
                    mensaje = "Libro eliminado"
                )
            },
            onDeletePersona = {
                val pId = state.personaSeleccionadaId ?: return@MainPantallaContent
                val persona = state.personas.find { it.id == pId } ?: return@MainPantallaContent
                if (persona.libros.isNotEmpty()) {
                    state = state.copy(error = "No se puede borrar porque tiene libros")
                } else {
                    val restantes = state.personas.filterNot { it.id == pId }
                    state = state.copy(
                        personas = restantes,
                        personaSeleccionadaId = restantes.firstOrNull()?.id,
                        libroSeleccionadoId = null,
                        mensaje = "Persona eliminada"
                    )
                }
            },
            onClearMessages = {
                state = state.copy(error = null, mensaje = null)
            }
        )
    }
}