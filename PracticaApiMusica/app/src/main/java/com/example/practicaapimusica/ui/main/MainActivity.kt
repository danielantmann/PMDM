package com.example.practicaapimusica.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.practicaapimusica.domain.model.Cancion
import com.example.practicaapimusica.domain.model.Usuario
import com.example.practicaapimusica.ui.common.DeviceConfiguration
import com.example.practicaapimusica.ui.common.currentDeviceConfiguration
import com.example.practicaapimusica.ui.components.CancionesLista
import com.example.practicaapimusica.ui.components.FormularioCancion
import com.example.practicaapimusica.ui.components.LoginForm
import com.example.practicaapimusica.ui.theme.Dimens
import com.example.practicaapimusica.ui.theme.PracticaApiMusicaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticaApiMusicaTheme {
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
        onNameChange = viewModel::onNameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLogin = viewModel::onLogin,
        onLogout = viewModel::onLogout,
        onSelectCancion = viewModel::onSelectCancion,
        onDeleteCancion = viewModel::onBorrar,
        onTituloChange = viewModel::onTituloChange,
        onBandaChange = viewModel::onBandaChange,
        onAnioChange = viewModel::onAnioChange,
        onGeneroIdChange = viewModel::onGeneroIdChange,
        onNuevaCancion = viewModel::onNuevaCancion,
        onCrear = viewModel::onCrear,
        onActualizar = viewModel::onActualizar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPantallaContent(
    state: MainState,
    snackbarHostState: SnackbarHostState,
    onNameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onSelectCancion: (Cancion) -> Unit,
    onDeleteCancion: (Cancion) -> Unit,
    onTituloChange: (String) -> Unit,
    onBandaChange: (String) -> Unit,
    onAnioChange: (String) -> Unit,
    onGeneroIdChange: (String) -> Unit,
    onNuevaCancion: () -> Unit,
    onCrear: () -> Unit,
    onActualizar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esPortrait = currentDeviceConfiguration() == DeviceConfiguration.MOBILE_PORTRAIT

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, contentDescription = null)
                        Spacer(Modifier.width(Dimens.spacingSmall))
                        Text("Música")
                    }
                },
                actions = {
                    if (state.usuario != null) {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Salir")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->

        if (state.cargando) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        if (esPortrait) {
            // PORTRAIT: lista arriba con scroll + formularios anclados abajo
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(Dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
            ) {
                CancionesLista(
                    canciones = state.canciones,
                    seleccionadoId = state.cancionForm.id,
                    onSelect = onSelectCancion,
                    onDelete = onDeleteCancion,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
                ) {
                    LoginForm(
                        state = state.loginForm,
                        onNameChange = onNameChange,
                        onPasswordChange = onPasswordChange,
                        onLogin = onLogin,
                        compacto = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HorizontalDivider()
                    FormularioCancion(
                        cancion = state.cancionForm,
                        habilitado = state.usuario != null && !state.cargando,
                        compacto = false,
                        onTituloChange = onTituloChange,
                        onBandaChange = onBandaChange,
                        onAnioChange = onAnioChange,
                        onGeneroIdChange = onGeneroIdChange,
                        onNueva = onNuevaCancion,
                        onGuardar = {
                            if (state.cancionForm.id == 0) onCrear() else onActualizar()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            // LANDSCAPE: TopBar full width + Row 50/50 con formularios compactos sin scroll
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(Dimens.paddingMedium),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
            ) {
                CancionesLista(
                    canciones = state.canciones,
                    seleccionadoId = state.cancionForm.id,
                    onSelect = onSelectCancion,
                    onDelete = onDeleteCancion,
                    modifier = Modifier
                        .weight(0.5f)
                        .fillMaxHeight()
                )

                Column(
                    modifier = Modifier
                        .weight(0.5f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
                ) {
                    LoginForm(
                        state = state.loginForm,
                        onNameChange = onNameChange,
                        onPasswordChange = onPasswordChange,
                        onLogin = onLogin,
                        compacto = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HorizontalDivider()
                    FormularioCancion(
                        cancion = state.cancionForm,
                        habilitado = state.usuario != null && !state.cargando,
                        compacto = true,
                        onTituloChange = onTituloChange,
                        onBandaChange = onBandaChange,
                        onAnioChange = onAnioChange,
                        onGeneroIdChange = onGeneroIdChange,
                        onNueva = onNuevaCancion,
                        onGuardar = {
                            if (state.cancionForm.id == 0) onCrear() else onActualizar()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// ─── PREVIEWS ────────────────────────────────────────────────

private fun previewCanciones() = listOf(
    Cancion(id = 1, titulo = "Alive", banda = "Pearl Jam", anio = 1991, genero = "Grunge", generoId = 2),
    Cancion(id = 2, titulo = "Black", banda = "Pearl Jam", anio = 1991, genero = "Grunge", generoId = 2),
    Cancion(id = 3, titulo = "Black Hole Sun", banda = "Soundgarden", anio = 1994, genero = "Grunge", generoId = 2)
)

@Composable
private fun PreviewContent(state: MainState) {
    PracticaApiMusicaTheme {
        MainPantallaContent(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            onNameChange = {},
            onPasswordChange = {},
            onLogin = {},
            onLogout = {},
            onSelectCancion = {},
            onDeleteCancion = {},
            onTituloChange = {},
            onBandaChange = {},
            onAnioChange = {},
            onGeneroIdChange = {},
            onNuevaCancion = {},
            onCrear = {},
            onActualizar = {}
        )
    }
}

@Preview(name = "Login Portrait", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun LoginPortraitPreview() = PreviewContent(MainState())

@Preview(name = "CRUD Portrait", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun CrudPortraitPreview() = PreviewContent(
    MainState(
        usuario = Usuario(id = 2, username = "oscar", nombre = "Oscar", email = "oscar@example.com"),
        canciones = previewCanciones(),
        cancionForm = previewCanciones().first()
    )
)

@Preview(name = "CRUD Landscape", showBackground = true, widthDp = 800, heightDp = 380)
@Composable
fun CrudLandscapePreview() = PreviewContent(
    MainState(
        usuario = Usuario(id = 2, username = "oscar", nombre = "Oscar", email = "oscar@example.com"),
        canciones = previewCanciones(),
        cancionForm = previewCanciones().first()
    )
)

@Preview(name = "Lista Vacía Portrait", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun ListaVaciaPreview() = PreviewContent(
    MainState(
        usuario = Usuario(id = 2, username = "oscar", nombre = "Oscar", email = "oscar@example.com"),
        canciones = emptyList()
    )
)