package com.cookiesforthought.domain.model
data class Session(
    val id: Long = 0L,
    val start: Long,              // epochMillis
    val end: Long?,               // epochMillis
    val mode: FocusMode,
    val targetMinutes: Int,
    val completed: Boolean,
    val cookiesEarned: Long
)
