package com.cookiesforthought.data.repository

import com.cookiesforthought.data.dao.SessionDao
import com.cookiesforthought.data.entities.SessionEntity
import com.cookiesforthought.domain.model.FocusMode
import com.cookiesforthought.domain.model.Session
import com.cookiesforthought.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepositoryImpl(
    private val sessionDao: SessionDao
) : SessionRepository {

    override fun observeSessions(): Flow<List<Session>> =
        sessionDao.observeAll().map { it.map { e -> e.toDomain() } }

    override fun observeCount(): Flow<Long> = sessionDao.observeCount()
    override fun observeCompletedCount(): Flow<Long> = sessionDao.observeCompletedCount()
    override fun observeLongestDuration(): Flow<Long?> = sessionDao.observeLongestDuration()

    override suspend fun startSession(mode: FocusMode, targetMinutes: Int): Long {
        val now = System.currentTimeMillis()
        val id = sessionDao.insert(
            SessionEntity(
                start = now,
                end = null,
                mode = mode.name,
                targetMinutes = targetMinutes,
                completed = false,
                cookiesEarned = 0
            )
        )
        return id
    }

    override suspend fun finishSession(id: Long, completed: Boolean, cookiesEarned: Long) {
        val now = System.currentTimeMillis()
        val e = sessionDao.getById(id) ?: return
        sessionDao.update(
            e.copy(
                end = now,
                completed = completed,
                cookiesEarned = cookiesEarned
            )
        )
    }
}
