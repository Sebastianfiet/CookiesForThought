package com.cookiesforthought.ui.screens.tips

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cookiesforthought.domain.model.TipCategory
import androidx.compose.ui.draw.alpha

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsScreen(vm: TipsViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            TipCategoryCard(
                title = "Técnicas de concentración",
                description = "Estrategias prácticas para entrenar la mente y reducir distracciones.",
                icon = { Icon(Icons.Outlined.CenterFocusStrong, contentDescription = null) },
                progress = "${s.unlockedConcentration} / ${s.totalConcentration} tips",
                onLearnMore = { vm.open(TipCategory.CONCENTRATION) }
            )

            TipCategoryCard(
                title = "Manejo del tiempo",
                description = "Métodos y herramientas para organizar tus actividades y priorizar.",
                icon = { Icon(Icons.Outlined.Timer, contentDescription = null) },
                progress = "${s.unlockedTime} / ${s.totalTime} tips",
                onLearnMore = { vm.open(TipCategory.TIME) }
            )
        }

        if (s.sheetCategory != null) {
            ModalBottomSheet(
                onDismissRequest = { vm.close() },
                dragHandle = { BottomSheetDefaults.DragHandle() }
            ) {
                TipsListSheet(
                    title = when (s.sheetCategory) {
                        TipCategory.CONCENTRATION -> "Tips de concentración"
                        TipCategory.TIME -> "Tips de manejo del tiempo"
                        else -> ""
                    },
                    items = s.sheetList
                )
            }
        }
    }
}

/* ---------- Card adaptativa ---------- */

@Composable
private fun TipCategoryCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    progress: String,
    onLearnMore: () -> Unit
) {
    // Punto de corte “compacto”: apila el contenido en pantallas estrechas
    val COMPACT_BREAKPOINT_DP = 420.dp

    BoxWithConstraints {
        val isCompact = maxWidth < COMPACT_BREAKPOINT_DP

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            if (isCompact) {
                // Layout en columna: más ancho para el texto y el botón va abajo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(Modifier.size(28.dp), contentAlignment = Alignment.Center) { icon() }
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text(
                        description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        progress,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FilledTonalButton(
                        onClick = onLearnMore,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Aprender más")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null)
                    }
                }
            } else {
                // Layout en fila: diseño “tablet / grande”
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(72.dp),
                        contentAlignment = Alignment.Center
                    ) { icon() }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            description,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            progress,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilledTonalButton(onClick = onLearnMore) {
                        Text("Aprender más")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }
    }
}

/* ---------- Hoja con la lista de tips ---------- */

@Composable
private fun TipsListSheet(
    title: String,
    items: List<TipUi>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            items(items, key = { it.id }) { tip ->
                val dim = if (tip.unlocked) 1f else 0.6f

                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(dim)          // “deshabilitado” visual cuando está bloqueado
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!tip.unlocked) {
                            Icon(Icons.Outlined.Lock, contentDescription = null)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (tip.unlocked) tip.text
                                else "Se desbloquea con ${tip.threshold.toAbbrev()} galletas",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            if (!tip.unlocked) {
                                Text(
                                    "Bloqueado",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/* ---------- Utils ---------- */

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
