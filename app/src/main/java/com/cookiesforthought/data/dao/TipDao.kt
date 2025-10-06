package com.cookiesforthought.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cookiesforthought.data.entities.TipEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TipDao {
    @Query("SELECT * FROM tips WHERE category = :category ORDER BY thresholdCookies ASC, id ASC")
    fun observeByCategory(category: String): Flow<List<TipEntity>>

    @Query("SELECT COUNT(*) FROM tips")
    suspend fun count(): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TipEntity>)
}
