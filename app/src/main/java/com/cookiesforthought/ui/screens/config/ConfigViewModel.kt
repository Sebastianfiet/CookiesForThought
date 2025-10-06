package com.cookiesforthought.ui.screens.config

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookiesforthought.core.AppModule
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ConfigUi(
    val sound: Boolean = true,
    val vibrate: Boolean = true,
    val versionName: String = "1.0.2" // fijo por ahora
)

class ConfigViewModel : ViewModel() {

    // Leemos DataStore existente (soundEnabled / vibrateEnabled)
    val ui: StateFlow<ConfigUi> =
        combine(
            AppModule.settings.soundEnabled,
            AppModule.settings.vibrateEnabled
        ) { sound, vibrate ->
            ConfigUi(sound = sound, vibrate = vibrate)
        }.stateIn(viewModelScope, SharingStarted.Eagerly, ConfigUi())

    fun setSound(enabled: Boolean) = viewModelScope.launch {
        AppModule.settings.setSound(enabled)
    }

    fun setVibrate(enabled: Boolean) = viewModelScope.launch {
        AppModule.settings.setVibrate(enabled)
    }
}
