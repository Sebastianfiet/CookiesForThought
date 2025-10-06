package com.cookiesforthought.domain.repository

import com.cookiesforthought.domain.model.Building
import kotlinx.coroutines.flow.Flow

interface BuildingRepository {
    fun observeAll(): Flow<List<Building>>
    suspend fun incrementOwned(buildingId: Int, delta: Int = 1)
}
