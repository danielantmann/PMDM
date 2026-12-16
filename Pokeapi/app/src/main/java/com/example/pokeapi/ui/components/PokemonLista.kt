package com.example.pokeapi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokeapi.domain.model.Pokemon
import com.example.pokeapi.ui.theme.Dimens

@Composable
fun PokemonLista(
    titulo: String,
    items: List<Pokemon>,
    seleccionadoId: Int?,
    onSelect: (Pokemon) -> Unit,
    modifier: Modifier = Modifier,
    horizontal: Boolean = true,
    scrollToSelected: Boolean = false
) {
    val listState = rememberLazyListState()

    // Scroll automático al Pokémon seleccionado (o buscado)
    var lastScrolledId by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(seleccionadoId, items.size) {
        if (scrollToSelected && seleccionadoId != null && seleccionadoId != lastScrolledId) {
            val index = items.indexOfFirst { it.id == seleccionadoId }
            if (index >= 0) {
                lastScrolledId = seleccionadoId
                listState.animateScrollToItem(index)
            }
        }
    }

    OutlinedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .then(if (horizontal) Modifier.fillMaxWidth() else Modifier.fillMaxSize())
                .padding(Dimens.paddingSmall),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (items.isEmpty()) {
                Text(
                    text = "Sin datos",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(Dimens.paddingSmall)
                )
            } else if (horizontal) {
                LazyRow(
                    state = listState,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items, key = { it.id }) { pokemon ->
                        PokemonTarjeta(
                            pokemon = pokemon,
                            seleccionado = pokemon.id == seleccionadoId,
                            onClick = { onSelect(pokemon) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(Dimens.spacingExtraSmall),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(items, key = { it.id }) { pokemon ->
                        PokemonFilaCompacta(
                            pokemon = pokemon,
                            seleccionado = pokemon.id == seleccionadoId,
                            onClick = { onSelect(pokemon) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonTarjeta(
    pokemon: Pokemon,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(104.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (seleccionado) 2.dp else 1.dp,
            color = if (seleccionado) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(Dimens.cornerRadiusMedium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.paddingSmall),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingExtraSmall)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = pokemon.imagenUrl,
                    contentDescription = pokemon.nombre,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(48.dp)
                )
            }
            Text(
                text = pokemon.nombre,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = "#${pokemon.id}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PokemonFilaCompacta(
    pokemon: Pokemon,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (seleccionado) 2.dp else 1.dp,
            color = if (seleccionado) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(Dimens.cornerRadiusSmall)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.paddingExtraSmall),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spacingSmall)
        ) {
            AsyncImage(
                model = pokemon.imagenUrl,
                contentDescription = pokemon.nombre,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pokemon.nombre,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = "#${pokemon.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}