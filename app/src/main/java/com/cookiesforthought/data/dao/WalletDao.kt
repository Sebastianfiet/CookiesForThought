package com.cookiesforthought.data.dao

import androidx.room.*
import com.cookiesforthought.data.entities.WalletEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallet WHERE id = 0")
    fun observe(): Flow<WalletEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WalletEntity)

    @Query("UPDATE wallet SET currentCookies = currentCookies + :delta WHERE id = 0")
    suspend fun addToCurrent(delta: Long)

    @Query("UPDATE wallet SET totalCookies = totalCookies + :delta WHERE id = 0")
    suspend fun addToTotal(delta: Long)

    @Query("SELECT * FROM wallet WHERE id = 0")
    suspend fun get(): WalletEntity?
}
