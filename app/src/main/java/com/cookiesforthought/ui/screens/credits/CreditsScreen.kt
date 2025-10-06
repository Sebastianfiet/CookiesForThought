package com.cookiesforthought.ui.screens.credits

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditsScreen() {
    val versionName = "1.0.2"
    val releaseDate = "6 de octubre de 2025"
    val minOs = "Android 8.0 o posterior"

    Scaffold(
        topBar = { TopAppBar(title = { Text("Créditos") }) }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Descripción
            ElevatedCard {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionTitle(icon = Icons.Outlined.Info, title = "Descripción")
                    Text(
                        "Cookies For Thought es una app de enfoque que convierte tus minutos de " +
                                "concentración en recompensas. Elige un modo de concentración y " +
                                "gana galletas que reflejan tu constancia. Incluye tienda de mejoras, " +
                                "consejos prácticos y estadísticas de progreso.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Creadores
            ElevatedCard {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionTitle(icon = Icons.Outlined.Person, title = "Creadores")
                    Text("• Sebastián Belalcázar Vivas", style = MaterialTheme.typography.bodyMedium)
                    Text("• Yulieth Gabriela Jaramillo Yela", style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Información de la app
            ElevatedCard {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SectionTitle(
                        icon = Icons.Outlined.Android,
                        title = "Información de la aplicación"
                    )
                    InfoRow(Icons.Outlined.Android, "SO requerido", minOs)
                    InfoRow(Icons.Outlined.CalendarMonth, "Fecha de lanzamiento", releaseDate)
                    InfoRow(Icons.Outlined.Sell, "Versión", versionName)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "© 2025 Cookies For Thought",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null)
        Column(Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
