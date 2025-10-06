package com.cookiesforthought.ui.screens.store

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.BackHand
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrecisionManufacturing
import androidx.compose.material.icons.outlined.TempleBuddhist
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(vm: StoreViewModel = viewModel()) {
    val s by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Tienda")
                        Text(
                            "CPM total: ${s.cpmTotal.toAbbrev()} • Cookies: ${s.walletCurrent.toAbbrev()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { inner ->
        Box(Modifier.padding(inner)) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(s.buildings, key = { it.id }) { b ->
                    BuildingCard(
                        b = b,
                        affordable = s.walletCurrent >= b.nextCost,
                        onBuy = { vm.buy(b) },
                        onInfo = { vm.openInfo(b) }
                    )
                }
            }

            // Info tipo “ventana”
            s.infoFor?.let { b ->
                ModalBottomSheet(
                    onDismissRequest = vm::closeInfo
                ) {
                    BuildingInfoSheet(b = b, onClose = vm::closeInfo, onBuy = { vm.buy(b) })
                }
            }
        }
    }
}

@Composable
private fun BuildingCard(
    b: BuildingUi,
    affordable: Boolean,
    onBuy: () -> Unit,
    onInfo: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = iconForBuilding(b.name),
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = "${b.name} — Owned: ${b.owned}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Aporta: ${b.cpmPer.toAbbrev()} CPM  •  Coste: ${b.nextCost.toAbbrev()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onInfo) {
                Icon(Icons.Outlined.Info, contentDescription = "Info")
            }

            Spacer(Modifier.width(8.dp))

            Button(onClick = onBuy, enabled = affordable) {
                Text("Comprar")
            }
        }
    }
}

@Composable
private fun BuildingInfoSheet(b: BuildingUi, onClose: () -> Unit, onBuy: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(iconForBuilding(b.name), contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Text(b.name, style = MaterialTheme.typography.headlineSmall)
        }

        Text("Cada ${b.name.lowercase()} produce ${b.cpmPer.toAbbrev()} cookies por minuto.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Posees: ${b.owned}  •  Producción total: ${b.cpmTotal.toAbbrev()} CPM",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Próximo coste: ${b.nextCost.toAbbrev()} cookies",
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onClose) { Text("Cerrar") }
            Button(onClick = onBuy) { Text("Comprar") }
        }

        Spacer(Modifier.height(8.dp))
    }
}

/* ----- Utiles ----- */

private fun iconForBuilding(name: String) = when (name.lowercase()) {
    "cursor"   -> Icons.Outlined.BackHand
    "mina"     -> Icons.Outlined.Diamond               // aproximación
    "fabrica", "fábrica" -> Icons.Outlined.PrecisionManufacturing
    "templo"   -> Icons.Outlined.TempleBuddhist
    "granja"   -> Icons.Outlined.Agriculture
    "banco"    -> Icons.Outlined.AccountBalance
    else       -> Icons.Outlined.PrecisionManufacturing
}

private fun Long.toAbbrev(): String {
    val v = this.toDouble()
    return when {
        v >= 1_000_000_000_000 -> String.format("%.1fT", v / 1e12)
        v >= 1_000_000_000     -> String.format("%.1fB", v / 1e9)
        v >= 1_000_000         -> String.format("%.1fM", v / 1e6)
        v >= 1_000             -> String.format("%.1fK", v / 1e3)
        else -> this.toString()
    }
}
private fun Double.toAbbrev(): String = this.toLong().toAbbrev()
