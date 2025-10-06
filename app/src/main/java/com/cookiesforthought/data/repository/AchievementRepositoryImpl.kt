package com.cookiesforthought.data.repository

import com.cookiesforthought.data.dao.AchievementDao
import com.cookiesforthought.data.entities.AchievementEntity
import com.cookiesforthought.data.local.SeedData
import com.cookiesforthought.domain.model.Achievement
import com.cookiesforthought.domain.model.AchievementType
import com.cookiesforthought.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private fun AchievementEntity.toDomain() = Achievement(
    id, AchievementType.valueOf(type), title, description, threshold, unlocked, unlockedAt
)

class AchievementRepositoryImpl(
    private val dao: AchievementDao
) : AchievementRepository {

    override fun observeAll(): Flow<List<Achievement>> =
        dao.observeAll().map { it.map { e -> e.toDomain() } }

    override suspend fun ensureSeed() {
        if (dao.count() == 0) dao.insertAll(SeedData.achievements)
    }

    override suspend fun markUnlocked(id: Int) {
        dao.markUnlocked(id, System.currentTimeMillis())
    }
}
