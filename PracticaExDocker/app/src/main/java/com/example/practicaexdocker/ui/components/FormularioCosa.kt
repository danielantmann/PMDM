package com.example.practicaexdocker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.practicaexdocker.domain.model.Cosa
import com.example.practicaexdocker.ui.theme.Dimens

@Composable
fun FormularioCosa(
    cosa: Cosa,
    habilitado: Boolean,
    onNombreChange: (String) -> Unit,
    onDescripcionChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val editando = cosa.id != 0

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
    ) {
        Text(
            text = if (editando) "Editar cosa" else "Nueva cosa",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = cosa.nombre,
            onValueChange = onNombreChange,
            label = { Text("Nombre") },
            singleLine = true,
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = cosa.descripcion,
            onValueChange = onDescripcionChange,
            label = { Text("Descripción") },
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
        ) {
            Button(
                onClick = onGuardar,
                enabled = habilitado,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (editando) "Actualizar" else "Guardar")
            }
            OutlinedButton(
                onClick = onBorrar,
                enabled = habilitado && editando,
                modifier = Modifier.weight(1f)
            ) {
                Text("Eliminar")
            }
        }
    }
}