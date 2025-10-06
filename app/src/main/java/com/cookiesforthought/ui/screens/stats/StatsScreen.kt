package com.cookiesforthought.ui.screens.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cookiesforthought.core.Notify

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(vm: StatsViewModel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()

    // Notificación cuando se desbloquea un logro
    val ctx = LocalContext.current
    LaunchedEffect(Unit) {
        vm.achievementEvents.collect { a ->
            Notify.showAchievement(
                context = ctx,
                title = "¡Logro desbloqueado!",
                text = a.title
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Stats & Achievements") })
        }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
        ) {
            TabRow(selectedTabIndex = s.tab) {
                Tab(
                    selected = s.tab == 0,
                    onClick = { vm.setTab(0) },
                    text = { Text("Estadísticas") }
                )
                Tab(
                    selected = s.tab == 1,
                    onClick = { vm.setTab(1) },
                    text = { Text("Logros") }
                )
            }

            when (s.tab) {
                0 -> StatsTab(
                    cookiesCurrent = s.cookiesCurrent,
                    cookiesTotal = s.cookiesTotal,
                    sessions = s.sessions,
                    sessionsCompleted = s.sessionsCompleted,
                    longestMin = s.longestDurationMin
                )
                else -> AchievementsTab(items = s.achievements)
            }
        }
    }
}

/* -------------------- UI: pestaña de estadísticas -------------------- */

@Composable
private fun StatsTab(
    cookiesCurrent: Long,
    cookiesTotal: Long,
    sessions: Long,
    sessionsCompleted: Long,
    longestMin: Long
) {
    val cards = listOf(
        Triple("Cookies actuales", cookiesCurrent.toAbbrev(), Icons.Outlined.Cookie),
        Triple("Cookies totales", cookiesTotal.toAbbrev(), Icons.Outlined.Cookie),
        Triple("Sesiones", sessions.toString(), Icons.Outlined.CheckCircle),
        Triple("Completadas", sessionsCompleted.toString(), Icons.Outlined.CheckCircle),
        Triple("Sesión más larga", "${longestMin} min", Icons.Outlined.Timer),
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(cards) { (title, value, icon) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(icon, contentDescription = null)
                    Column(Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            value,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

/* -------------------- UI: pestaña de logros -------------------- */

@Composable
private fun AchievementsTab(items: List<AchievementUi>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.id }) { a ->
            // Para “bloqueado”, bajamos la opacidad visual
            val alpha = if (a.unlocked) 1f else 0.6f

            // Usa ElevatedCard SIN 'enabled' (tu M3 no lo soporta)
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(alpha),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (a.unlocked) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                    } else {
                        Icon(Icons.Outlined.Lock, contentDescription = null)
                    }

                    Column(Modifier.weight(1f)) {
                        Text(a.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            a.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (a.unlocked) "Completado"
                            else "Progreso: ${a.progress}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

/* -------------------- Utils locales (abreviación) -------------------- */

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
