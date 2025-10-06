package com.cookiesforthought.ui.screens.tips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookiesforthought.core.AppModule
import com.cookiesforthought.domain.model.Tip
import com.cookiesforthought.domain.model.TipCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

data class TipUi(
    val id: Int,
    val text: String,
    val unlocked: Boolean,
    val threshold: Long
)

data class TipsUiState(
    val unlockedConcentration: Int = 0,
    val totalConcentration: Int = 0,
    val unlockedTime: Int = 0,
    val totalTime: Int = 0,
    val sheetCategory: TipCategory? = null,
    val sheetList: List<TipUi> = emptyList()
)

class TipsViewModel : ViewModel() {

    private val selected = MutableStateFlow<TipCategory?>(null)

    private fun Tip.toUi(total: Long) = TipUi(
        id = id,
        text = text,
        unlocked = total >= thresholdCookies,
        threshold = thresholdCookies
    )

    val state: StateFlow<TipsUiState> = combine(
        AppModule.walletRepository.totalCookies,                 // usamos galletas totales
        AppModule.tipRepository.observe(TipCategory.CONCENTRATION),
        AppModule.tipRepository.observe(TipCategory.TIME),
        selected
    ) { total, conc, time, sel ->
        val concUi = conc.map { it.toUi(total) }
        val timeUi = time.map { it.toUi(total) }
        TipsUiState(
            unlockedConcentration = concUi.count { it.unlocked },
            totalConcentration = concUi.size,
            unlockedTime = timeUi.count { it.unlocked },
            totalTime = timeUi.size,
            sheetCategory = sel,
            sheetList = when (sel) {
                TipCategory.CONCENTRATION -> concUi
                TipCategory.TIME -> timeUi
                else -> emptyList()
            }
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TipsUiState())

    fun open(cat: TipCategory) { selected.value = cat }
    fun close() { selected.value = null }
}
