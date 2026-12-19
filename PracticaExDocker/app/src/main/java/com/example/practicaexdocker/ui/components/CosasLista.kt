package com.example.practicaexdocker.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.practicaexdocker.domain.model.Cosa
import com.example.practicaexdocker.ui.theme.Dimens

@Composable
fun CosasLista(
    cosas: List<Cosa>,
    seleccionadoId: Int,
    onSelect: (Cosa) -> Unit,
    modifier: Modifier = Modifier
) {
    if (cosas.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "No hay cosas todavía",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
        ) {
            items(cosas, key = { it.id }) { cosa ->
                val seleccionada = cosa.id == seleccionadoId
                Card(
                    onClick = { onSelect(cosa) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (seleccionada)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(Modifier.padding(Dimens.paddingMedium)) {
                        Text(
                            text = cosa.nombre,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = cosa.descripcion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}