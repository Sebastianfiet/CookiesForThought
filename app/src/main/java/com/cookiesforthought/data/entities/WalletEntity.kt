package com.cookiesforthought.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet")
data class WalletEntity(
    @PrimaryKey val id: Int = 0,
    val currentCookies: Long,
    val totalCookies: Long
)
