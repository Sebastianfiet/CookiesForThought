package com.cookiesforthought.data.dao

import androidx.room.*
import com.cookiesforthought.data.entities.AchievementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY id ASC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<AchievementEntity>)

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun count(): Int

    @Query("UPDATE achievements SET unlocked = 1, unlockedAt = :ts WHERE id = :id AND unlocked = 0")
    suspend fun markUnlocked(id: Int, ts: Long)
}
