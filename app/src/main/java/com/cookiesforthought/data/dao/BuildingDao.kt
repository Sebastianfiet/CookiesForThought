package com.cookiesforthought.data.dao

import androidx.room.*
import com.cookiesforthought.data.entities.BuildingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BuildingDao {
    @Query("SELECT * FROM buildings ORDER BY id")
    fun observeAll(): Flow<List<BuildingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BuildingEntity>)

    @Query("UPDATE buildings SET owned = owned + :delta WHERE id = :id")
    suspend fun incrementOwned(id: Int, delta: Int)

    @Query("SELECT * FROM buildings WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): BuildingEntity?
}
