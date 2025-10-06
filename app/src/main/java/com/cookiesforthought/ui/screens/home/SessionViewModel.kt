package com.cookiesforthought.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookiesforthought.core.AppModule
import com.cookiesforthought.domain.model.FocusMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.floor

sealed interface SessionEvent {
    data class Completed(val cookiesEarned: Long, val successful: Boolean, val extreme: Boolean) : SessionEvent
}

data class SessionUiState(
    val activeSessionId: Long? = null,
    val mode: FocusMode? = null,
    val targetMinutes: Int = 0,
    val secondsLeft: Int = 0,
    val secondsElapsed: Int = 0,
    val running: Boolean = false,
    val cpmAtStart: Double = 0.0,
    val estimatedNow: Long = 0L,        // preview acumulado a cada segundo
    val estimatedIfComplete: Long = 0L  // preview si completa
)

class SessionViewModel : ViewModel() {

    private val _state = MutableStateFlow(SessionUiState())
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<SessionEvent>()
    val events: SharedFlow<SessionEvent> = _events.asSharedFlow()

    private var tickerJob: Job? = null
    private var cpmAtStart: Double = 0.0

    fun start(mode: FocusMode, minutes: Int) = viewModelScope.launch {
        val buildings = AppModule.buildingRepository.observeAll().first()
        cpmAtStart = AppModule.EconomyConfig.BASE_CPM + buildings.sumOf { it.cpm * it.owned }
        val totalSec = minutes * 60
        val cps = cpmAtStart / 60.0
        val estCompleteBase = floor(cps * totalSec).toLong()
        val estComplete = if (mode == FocusMode.EXTREME)
            floor(estCompleteBase * AppModule.EconomyConfig.extremeMultiplier(minutes)).toLong()
        else estCompleteBase

        val id = AppModule.sessionRepository.startSession(mode, minutes)
        _state.value = SessionUiState(
            activeSessionId = id,
            mode = mode,
            targetMinutes = minutes,
            secondsLeft = totalSec,
            secondsElapsed = 0,
            running = true,
            cpmAtStart = cpmAtStart,
            estimatedNow = 0L,
            estimatedIfComplete = estComplete
        )
        startTicker()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            val cps = cpmAtStart / 60.0
            while (_state.value.running && _state.value.secondsLeft > 0) {
                delay(1000)
                val s = _state.value
                val elapsed = s.secondsElapsed + 1
                val estNow = floor(cps * elapsed).toLong()
                _state.value = s.copy(
                    secondsLeft = s.secondsLeft - 1,
                    secondsElapsed = elapsed,
                    estimatedNow = estNow
                )
                if (_state.value.secondsLeft <= 0) finish(successful = true)
            }
        }
    }

    fun finish(successful: Boolean) = viewModelScope.launch {
        tickerJob?.cancel()
        val s = _state.value
        val id = s.activeSessionId ?: return@launch

        // Cálculo final
        val cps = cpmAtStart / 60.0
        val secondsEffective = s.secondsElapsed
        var earned = cps * secondsEffective
        if (s.mode == FocusMode.EXTREME) {
            earned = if (successful) {
                earned * AppModule.EconomyConfig.extremeMultiplier(s.targetMinutes)
            } else 0.0
        }
        val cookies = floor(earned).toLong().coerceAtLeast(0L)

        AppModule.sessionRepository.finishSession(id, completed = successful, cookiesEarned = cookies)
        if (cookies > 0) {
            AppModule.walletRepository.addToCurrent(cookies)
            AppModule.walletRepository.addToTotal(cookies)
        }

        _events.emit(SessionEvent.Completed(cookies, successful, s.mode == FocusMode.EXTREME))
        _state.value = SessionUiState()
    }
}
