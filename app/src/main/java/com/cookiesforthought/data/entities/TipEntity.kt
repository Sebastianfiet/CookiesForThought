package com.cookiesforthought.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tips")
data class TipEntity(
    @PrimaryKey val id: Int,
    val category: String,     // "CONCENTRATION" | "TIME"
    val text: String,
    val thresholdCookies: Long
)
