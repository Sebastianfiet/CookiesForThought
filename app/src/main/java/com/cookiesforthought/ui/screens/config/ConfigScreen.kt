package com.cookiesforthought.ui.screens.config

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cookiesforthought.core.Notify

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(vm: ConfigViewModel = viewModel()) {
    val s by vm.ui.collectAsStateWithLifecycle()
    val ctx = LocalContext.current

    Scaffold(
        topBar = { TopAppBar(title = { Text("Configuración") }) }
    ) { inner ->
        Column(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
        ) {

            // ==== Preferencias ====
            SectionTitle("Preferencias")
            SettingsSwitchRow(
                title = "Sonido al completar",
                subtitle = "Reproduce un aviso sonoro al finalizar una sesión.",
                checked = s.sound,
                onCheckedChange = vm::setSound
            )
            Divider()
            SettingsSwitchRow(
                title = "Vibrar al completar",
                subtitle = "Vibra brevemente al finalizar una sesión.",
                checked = s.vibrate,
                onCheckedChange = vm::setVibrate
            )

            Spacer(Modifier.height(24.dp))

            // ==== Notificaciones ====
            SectionTitle("Notificaciones")
            ElevatedCard(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Probar notificación", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Muestra un ejemplo de notificación de sesión completada " +
                                "(usa los permisos que ya solicita la app).",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            // Notificación de prueba
                            Notify.showCompleted(
                                context = ctx,
                                cookies = 123,
                                successful = true,
                                extreme = false
                            )
                        }
                    ) { Text("Probar ahora") }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ==== Acerca de ====
            SectionTitle("Acerca de")
            ListItem(
                leadingContent = { Icon(Icons.Outlined.Info, contentDescription = null) },
                headlineContent = { Text("Versión") },
                supportingContent = { Text(s.versionName) }
            )
        }
    }
}

/* ---------- UI helpers ---------- */

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        },
        modifier = Modifier.fillMaxWidth()
    )
}
