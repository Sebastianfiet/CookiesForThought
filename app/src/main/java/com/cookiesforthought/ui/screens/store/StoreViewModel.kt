package com.cookiesforthought.ui.screens.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookiesforthought.core.AppModule
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.roundToLong

data class BuildingUi(
    val id: Int,
    val name: String,
    val owned: Int,
    val cpmPer: Double,
    val cpmTotal: Double,
    val nextCost: Long
)

data class StoreUiState(
    val buildings: List<BuildingUi> = emptyList(),
    val walletCurrent: Long = 0L,
    val cpmTotal: Double = 0.0,
    val infoFor: BuildingUi? = null
)

class StoreViewModel : ViewModel() {

    private val infoSel = MutableStateFlow<BuildingUi?>(null)

    private val buildingsFlow = AppModule.buildingRepository.observeAll()     // Flow<List<Building>>
    private val walletFlow = AppModule.walletRepository.currentCookies        // Flow<Long>

    val state: StateFlow<StoreUiState> =
        combine(buildingsFlow, walletFlow, infoSel) { buildings, wallet, info ->
            val list = buildings.map { b ->
                val nextCost = (
                        b.baseCost.toDouble() *
                                AppModule.EconomyConfig.GAMMA.pow(b.owned.toDouble())
                        ).roundToLong()

                val cpmTotal = b.cpm * b.owned

                BuildingUi(
                    id = b.id,
                    name = b.name,
                    owned = b.owned,
                    cpmPer = b.cpm,
                    cpmTotal = cpmTotal,
                    nextCost = nextCost
                )
            }

            val cpmTotal = AppModule.EconomyConfig.BASE_CPM + list.sumOf { it.cpmTotal }

            StoreUiState(
                buildings = list,
                walletCurrent = wallet,
                cpmTotal = cpmTotal,
                infoFor = info
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, StoreUiState())

    fun openInfo(b: BuildingUi) { infoSel.value = b }
    fun closeInfo() { infoSel.value = null }

    fun buy(b: BuildingUi) {
        viewModelScope.launch {
            val cur = AppModule.walletRepository.currentCookies.first()
            if (cur >= b.nextCost) {
                // Gastar y subir owned
                AppModule.walletRepository.addToCurrent(delta = -b.nextCost)
                AppModule.buildingRepository.incrementOwned(buildingId = b.id, delta = 1) // <-- FIXED
            }
        }
    }
}
