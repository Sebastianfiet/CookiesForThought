package com.cookiesforthought.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val start: Long,
    val end: Long?,
    val mode: String,          // "NORMAL" | "EXTREME"
    val targetMinutes: Int,
    val completed: Boolean,
    val cookiesEarned: Long
)
