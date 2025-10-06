package com.cookiesforthought.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookiesforthought.core.AppModule
import com.cookiesforthought.domain.model.Achievement
import com.cookiesforthought.domain.model.AchievementType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AchievementUi(
    val id: Int,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progress: String
)

data class StatsUiState(
    val cookiesCurrent: Long = 0,
    val cookiesTotal: Long = 0,
    val sessions: Long = 0,
    val sessionsCompleted: Long = 0,
    val longestDurationMin: Long = 0,
    val achievements: List<AchievementUi> = emptyList(),
    val tab: Int = 0 // 0=Stats, 1=Logros
)

private data class CoreStats(
    val cur: Long,
    val tot: Long,
    val sess: Long,
    val done: Long,
    val longestMs: Long?
)

class StatsViewModel : ViewModel() {

    // Flows tipados
    private val cookiesCurrent: Flow<Long> = AppModule.walletRepository.currentCookies
    private val cookiesTotal:   Flow<Long> = AppModule.walletRepository.totalCookies

    private val sessions: Flow<Long>          = AppModule.sessionRepository.observeCount()
    private val sessionsCompleted: Flow<Long> = AppModule.sessionRepository.observeCompletedCount()
    private val longestMsFlow: Flow<Long?>    = AppModule.sessionRepository.observeLongestDuration()

    // Tipo explícito aquí
    private val achievementsFlow: Flow<List<Achievement>> =
        AppModule.achievementRepository.observeAll()

    private val _state = MutableStateFlow(StatsUiState())
    val state: StateFlow<StatsUiState> = _state.asStateFlow()

    private val _achievementEvents = MutableSharedFlow<Achievement>(extraBufferCapacity = 1)
    val achievementEvents: SharedFlow<Achievement> = _achievementEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            // 1) Combino los 5 básicos
            val coreFlow: Flow<CoreStats> =
                combine(cookiesCurrent, cookiesTotal, sessions, sessionsCompleted, longestMsFlow)
                { cur: Long, tot: Long, sess: Long, done: Long, longestMs: Long? ->
                    CoreStats(cur, tot, sess, done, longestMs)
                }

            // 2) Ahora combino core + achievements
            coreFlow
                .combine(achievementsFlow) { core: CoreStats, achs: List<Achievement> ->
                    val longestMin = (core.longestMs ?: 0L) / 60_000L

                    val ui = achs.map { a ->
                        val unlockedNow = when (a.type) {
                            AchievementType.COOKIES  -> core.tot   >= a.threshold
                            AchievementType.SESSIONS -> core.done  >= a.threshold
                            AchievementType.DURATION -> longestMin >= a.threshold
                        }

                        if (unlockedNow && !a.unlocked) {
                            viewModelScope.launch {
                                AppModule.achievementRepository.markUnlocked(a.id)
                                _achievementEvents.emit(a.copy(unlocked = true))
                            }
                        }

                        AchievementUi(
                            id = a.id,
                            title = a.title,
                            description = a.description,
                            unlocked = a.unlocked || unlockedNow,
                            progress = when (a.type) {
                                AchievementType.COOKIES  -> "${core.tot}/${a.threshold}"
                                AchievementType.SESSIONS -> "${core.done}/${a.threshold}"
                                AchievementType.DURATION -> "${longestMin}m/${a.threshold}m"
                            }
                        )
                    }.sortedBy { it.id }

                    StatsUiState(
                        cookiesCurrent     = core.cur,
                        cookiesTotal       = core.tot,
                        sessions           = core.sess,
                        sessionsCompleted  = core.done,
                        longestDurationMin = longestMin,
                        achievements       = ui,
                        tab                = _state.value.tab
                    )
                }
                .collect { _state.value = it }
        }
    }

    fun setTab(index: Int) {
        _state.update { it.copy(tab = index) }
    }
}
