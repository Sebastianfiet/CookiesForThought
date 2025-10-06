package com.cookiesforthought.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: Int,
    val type: String,            // "COOKIES" | "SESSIONS" | "DURATION"
    val title: String,
    val description: String,
    val threshold: Long,         // cookies totales, nº de sesiones, o minutos
    val unlocked: Boolean,
    val unlockedAt: Long?        // epoch millis
)
