package com.cookiesforthought.data.dao

import androidx.room.*
import com.cookiesforthought.data.entities.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Update
    suspend fun update(session: SessionEntity)

    @Query("SELECT * FROM sessions ORDER BY start DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Query("SELECT COUNT(*) FROM sessions")
    fun observeCount(): Flow<Long>

    @Query("SELECT COUNT(*) FROM sessions WHERE completed = 1")
    fun observeCompletedCount(): Flow<Long>

    // OJO: escapamos la columna `end`
    @Query("SELECT MAX(`end` - start) FROM sessions WHERE `end` IS NOT NULL")
    fun observeLongestDuration(): Flow<Long?>

    @Query("SELECT * FROM sessions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SessionEntity?
}

