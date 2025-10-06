package com.cookiesforthought.domain.model

enum class AchievementType { COOKIES, SESSIONS, DURATION }

data class Achievement(
    val id: Int,
    val type: AchievementType,
    val title: String,
    val description: String,
    val threshold: Long,
    val unlocked: Boolean,
    val unlockedAt: Long?
)
