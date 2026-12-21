package com.example.practicaapimusica.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.example.practicaapimusica.domain.model.Cancion
import com.example.practicaapimusica.ui.theme.Dimens

@Composable
fun FormularioCancion(
    cancion: Cancion,
    habilitado: Boolean,
    compacto: Boolean = false,
    onTituloChange: (String) -> Unit,
    onBandaChange: (String) -> Unit,
    onAnioChange: (String) -> Unit,
    onGeneroIdChange: (String) -> Unit,
    onNueva: () -> Unit,
    onGuardar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val editando = cancion.id != 0

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (editando) "Editar canción" else "Nueva canción",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            if (editando) {
                TextButton(onClick = onNueva) {
                    Text("Nueva")
                }
            }
        }

        if (compacto) {
            // LANDSCAPE: 2 filas compactas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
            ) {
                OutlinedTextField(
                    value = cancion.titulo,
                    onValueChange = onTituloChange,
                    label = { Text("Título") },
                    singleLine = true,
                    enabled = habilitado,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cancion.banda,
                    onValueChange = onBandaChange,
                    label = { Text("Banda") },
                    singleLine = true,
                    enabled = habilitado,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
            ) {
                OutlinedTextField(
                    value = if (cancion.anio == 0) "" else cancion.anio.toString(),
                    onValueChange = onAnioChange,
                    label = { Text("Año") },
                    singleLine = true,
                    enabled = habilitado,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cancion.generoId.toString(),
                    onValueChange = onGeneroIdChange,
                    label = { Text("Género ID") },
                    singleLine = true,
                    enabled = habilitado,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onGuardar,
                    enabled = habilitado,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (editando) "Actualizar" else "Guardar")
                }
            }
        } else {
            // PORTRAIT: vertical
            OutlinedTextField(
                value = cancion.titulo,
                onValueChange = onTituloChange,
                label = { Text("Título") },
                singleLine = true,
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = cancion.banda,
                onValueChange = onBandaChange,
                label = { Text("Banda") },
                singleLine = true,
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
            ) {
                OutlinedTextField(
                    value = if (cancion.anio == 0) "" else cancion.anio.toString(),
                    onValueChange = onAnioChange,
                    label = { Text("Año") },
                    singleLine = true,
                    enabled = habilitado,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cancion.generoId.toString(),
                    onValueChange = onGeneroIdChange,
                    label = { Text("Género ID") },
                    singleLine = true,
                    enabled = habilitado,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = if (cancion.genero.isNotBlank()) {
                        { Text("Actual: ${cancion.genero}") }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = onGuardar,
                enabled = habilitado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (editando) "Actualizar" else "Guardar")
            }
        }
    }
}