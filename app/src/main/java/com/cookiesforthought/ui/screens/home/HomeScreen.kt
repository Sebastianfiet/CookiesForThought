package com.cookiesforthought.ui.screens.home

import android.annotation.SuppressLint
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cookie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cookiesforthought.core.AppModule
import com.cookiesforthought.core.Notify
import com.cookiesforthought.domain.model.FocusMode
import kotlin.math.roundToInt

@Composable
fun HomeScreen(vm: SessionViewModel = viewModel()) {
    val s by vm.state.collectAsState()

    // CPM y cookies totales actuales
    val buildings by AppModule.buildingRepository.observeAll()
        .collectAsState(initial = emptyList())
    val cpm = AppModule.EconomyConfig.BASE_CPM + buildings.sumOf { it.cpm * it.owned }
    val currentCookies by AppModule.walletRepository.currentCookies.collectAsState(initial = 0L)

    // Settings
    val soundEnabled by AppModule.settings.soundEnabled.collectAsState(initial = true)
    val vibrateEnabled by AppModule.settings.vibrateEnabled.collectAsState(initial = true)

    // Efectos al completar
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        vm.events.collect { ev ->
            when (ev) {
                is SessionEvent.Completed -> {
                    if (soundEnabled) playNotificationSound(context)
                    if (vibrateEnabled) vibrateShort(context)
                    Notify.showCompleted(context, ev.cookiesEarned, ev.successful, ev.extreme)
                }
            }
        }
    }

    var minutes by remember { mutableIntStateOf(25) }

    if (!s.running) {
        // Pantalla previa a la sesión
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Totales + CPM
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${currentCookies} galletas",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "${"%.2f".format(cpm)} galletas/min",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Mensaje + galleta grande
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.Cookie,
                    contentDescription = null,
                    modifier = Modifier.size(140.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "¡Las galletas te esperan!\n¿Cómo planeas concentrarte hoy?",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }

            // Selector + botones
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Duración (min)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Slider(
                    value = minutes.toFloat(),
                    onValueChange = { minutes = it.roundToInt().coerceIn(5, 180) },
                    valueRange = 5f..180f,
                    steps = (180 - 5 - 1),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("$minutes min", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(16.dp))
                FilledTonalButton(
                    onClick = { vm.start(FocusMode.NORMAL, minutes) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Concentración normal") }
                Spacer(Modifier.height(10.dp))
                ElevatedButton(
                    onClick = { vm.start(FocusMode.EXTREME, minutes) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Concentración extrema") }
            }
        }
    } else {
        // Pantalla durante la sesión
        val totalSeconds = s.targetMinutes * 60
        val progress = if (totalSeconds > 0) s.secondsElapsed / totalSeconds.toFloat() else 0f
        val mm = (s.secondsLeft / 60).toString().padStart(2, '0')
        val ss = (s.secondsLeft % 60).toString().padStart(2, '0')

        var showConfirm by remember { mutableStateOf(false) }
        if (showConfirm) {
            AlertDialog(
                onDismissRequest = { showConfirm = false },
                confirmButton = {
                    TextButton(onClick = { showConfirm = false; vm.finish(successful = false) }) {
                        Text("Sí, terminar")
                    }
                },
                dismissButton = { TextButton(onClick = { showConfirm = false }) { Text("Cancelar") } },
                title = { Text("¿Terminar sesión?") },
                text = {
                    Text(
                        if (s.mode == FocusMode.EXTREME)
                            "Estás en modo Extremo. Si terminas antes, perderás todas las cookies de esta sesión."
                        else "Se guardarán las cookies generadas hasta ahora."
                    )
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Modo: ${s.mode}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))

            // API nueva: progress como lambda
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(100.dp)
            )
            Spacer(Modifier.height(12.dp))

            Text("$mm:$ss", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(6.dp))
            Text("CPM al inicio: ${"%.2f".format(s.cpmAtStart)}")
            Spacer(Modifier.height(12.dp))
            Text("Estimadas ahora: ${s.estimatedNow}")
            Text("Si completas: ${s.estimatedIfComplete}")

            Spacer(Modifier.height(20.dp))
            if (s.secondsLeft > 0) {
                Button(
                    onClick = {
                        if (s.mode == FocusMode.EXTREME) showConfirm = true
                        else vm.finish(successful = false)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Terminar ahora") }
            }
        }
    }
}

private fun playNotificationSound(context: Context) {
    runCatching {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        RingtoneManager.getRingtone(context, uri)?.play()
    }
}

@SuppressLint("MissingPermission") // Tenemos <uses-permission android:name="android.permission.VIBRATE"/>
private fun vibrateShort(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= 31) {
            val vm = context.getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            @Suppress("DEPRECATION")
            v.vibrate(150)
        }
    }
}
