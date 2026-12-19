package com.example.practicaexdocker.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.practicaexdocker.domain.model.Cosa
import com.example.practicaexdocker.domain.model.Usuario
import com.example.practicaexdocker.ui.common.DeviceConfiguration
import com.example.practicaexdocker.ui.common.currentDeviceConfiguration
import com.example.practicaexdocker.ui.components.CosasLista
import com.example.practicaexdocker.ui.components.FormularioCosa
import com.example.practicaexdocker.ui.components.LoginForm
import com.example.practicaexdocker.ui.theme.Dimens
import com.example.practicaexdocker.ui.theme.PracticaExDockerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticaExDockerTheme {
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
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onEmailChange = viewModel::onEmailChange,
        onNombreChange = viewModel::onNombreChange,
        onLogin = viewModel::onLogin,
        onRegister = viewModel::onRegister,
        onLogout = viewModel::onLogout,
        onSelectCosa = viewModel::onSelectCosa,
        onNombreCosaChange = viewModel::onNombreCosaChange,
        onDescripcionCosaChange = viewModel::onDescripcionCosaChange,
        onCrear = viewModel::onCrear,
        onActualizar = viewModel::onActualizar,
        onBorrar = viewModel::onBorrar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainPantallaContent(
    state: MainState,
    snackbarHostState: SnackbarHostState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onNombreChange: (String) -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onLogout: () -> Unit,
    onSelectCosa: (Cosa) -> Unit,
    onNombreCosaChange: (String) -> Unit,
    onDescripcionCosaChange: (String) -> Unit,
    onCrear: () -> Unit,
    onActualizar: () -> Unit,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val topBar: @Composable () -> Unit = {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.List, contentDescription = null)
                    Spacer(Modifier.width(Dimens.spacingSmall))
                    Text("Cosas")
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

    val formularios: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingLarge)
        ) {
            LoginForm(
                state = state.loginForm,
                onUsernameChange = onUsernameChange,
                onPasswordChange = onPasswordChange,
                onEmailChange = onEmailChange,
                onNombreChange = onNombreChange,
                onLogin = onLogin,
                onRegister = onRegister,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider()

            FormularioCosa(
                cosa = state.cosaForm,
                habilitado = state.usuario != null,
                onNombreChange = onNombreCosaChange,
                onDescripcionChange = onDescripcionCosaChange,
                onGuardar = {
                    if (state.cosaForm.id == 0) onCrear() else onActualizar()
                },
                onBorrar = onBorrar,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (currentDeviceConfiguration() == DeviceConfiguration.MOBILE_PORTRAIT) {

        Scaffold(
            modifier = modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = topBar
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(Dimens.paddingMedium),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
            ) {
                if (state.cargando) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                CosasLista(
                    cosas = state.cosas,
                    seleccionadoId = state.cosaForm.id,
                    onSelect = onSelectCosa,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )

                formularios()
            }
        }

    } else {

        Scaffold(
            modifier = modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(Dimens.paddingMedium),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.5f)
                        .fillMaxHeight()
                ) {
                    topBar()
                    if (state.cargando) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.height(Dimens.spacingSmall))
                    CosasLista(
                        cosas = state.cosas,
                        seleccionadoId = state.cosaForm.id,
                        onSelect = onSelectCosa,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(0.5f)
                        .fillMaxHeight()
                ) {
                    formularios()
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// PREVIEWS
// ─────────────────────────────────────────────────────────────

private fun previewCosas() = listOf(
    Cosa(id = 1, userId = 3, nombre = "Ibuprofeno", descripcion = "Pa la cabeza"),
    Cosa(id = 2, userId = 3, nombre = "Paracetamol", descripcion = "Pa la fiebre")
)

@Composable
private fun PreviewContent(state: MainState) {
    PracticaExDockerTheme {
        MainPantallaContent(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            onUsernameChange = {},
            onPasswordChange = {},
            onEmailChange = {},
            onNombreChange = {},
            onLogin = {},
            onRegister = {},
            onLogout = {},
            onSelectCosa = {},
            onNombreCosaChange = {},
            onDescripcionCosaChange = {},
            onCrear = {},
            onActualizar = {},
            onBorrar = {}
        )
    }
}

@Preview(name = "Portrait (sin login)", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun PortraitPreview() = PreviewContent(MainState())

@Preview(name = "Portrait (logueado)", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun PortraitLogeadoPreview() = PreviewContent(
    MainState(
        usuario = Usuario(id = 3, username = "juan", nombre = "Juan", email = "test@test.com"),
        cosas = previewCosas(),
        cosaForm = Cosa(id = 1, userId = 3, nombre = "Ibuprofeno", descripcion = "Pa la cabeza")
    )
)

@Preview(name = "Landscape (logueado)", showBackground = true, widthDp = 800, heightDp = 380)
@Composable
fun LandscapePreview() = PreviewContent(
    MainState(
        usuario = Usuario(id = 3, username = "juan", nombre = "Juan", email = "test@test.com"),
        cosas = previewCosas(),
        cosaForm = Cosa(id = 1, userId = 3, nombre = "Ibuprofeno", descripcion = "Pa la cabeza")
    )
)