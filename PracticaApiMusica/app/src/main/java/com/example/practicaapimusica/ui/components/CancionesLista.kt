package com.example.practicaapimusica.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.practicaapimusica.domain.model.Cancion
import com.example.practicaapimusica.ui.theme.Dimens

@Composable
fun CancionesLista(
    canciones: List<Cancion>,
    seleccionadoId: Int,
    onSelect: (Cancion) -> Unit,
    onDelete: (Cancion) -> Unit,
    modifier: Modifier = Modifier
) {
    if (canciones.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "No tienes canciones todavía",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
        ) {
            items(canciones, key = { it.id }) { cancion ->
                val seleccionada = cancion.id == seleccionadoId

                Card(
                    onClick = { onSelect(cancion) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (seleccionada)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Dimens.paddingMedium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Círculo con iniciales de la banda
                        Box(
                            modifier = Modifier
                                .size(Dimens.avatarSize)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = inicialesDe(cancion.banda),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        Spacer(Modifier.width(Dimens.spacingMedium))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cancion.titulo,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${cancion.banda} · ${cancion.anio}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Género: ${cancion.genero}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (seleccionada) {
                            IconButton(onClick = { onDelete(cancion) }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar canción",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun inicialesDe(banda: String): String {
    val palabras = banda.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        palabras.isEmpty() -> "?"
        palabras.size == 1 -> palabras.first().take(2).uppercase()
        else -> (palabras[0].first().toString() + palabras[1].first().toString()).uppercase()
    }
}