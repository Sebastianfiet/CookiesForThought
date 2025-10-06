package com.cookiesforthought.domain.repository

import com.cookiesforthought.domain.model.Achievement
import kotlinx.coroutines.flow.Flow

interface AchievementRepository {
    fun observeAll(): Flow<List<Achievement>>
    suspend fun ensureSeed()
    suspend fun markUnlocked(id: Int)
}
