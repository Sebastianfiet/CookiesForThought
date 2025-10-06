package com.cookiesforthought.domain.repository

import com.cookiesforthought.domain.model.FocusMode
import com.cookiesforthought.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSessions(): Flow<List<Session>>
    fun observeCount(): Flow<Long>
    fun observeCompletedCount(): Flow<Long>
    fun observeLongestDuration(): Flow<Long?>

    suspend fun startSession(mode: FocusMode, targetMinutes: Int): Long
    suspend fun finishSession(id: Long, completed: Boolean, cookiesEarned: Long)
}
