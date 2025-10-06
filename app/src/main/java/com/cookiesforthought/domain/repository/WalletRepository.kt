package com.cookiesforthought.domain.repository

import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    val currentCookies: Flow<Long>
    val totalCookies: Flow<Long>
    suspend fun ensureExists()
    suspend fun addToCurrent(delta: Long)
    suspend fun addToTotal(delta: Long)
    suspend fun spend(amount: Long): Boolean
}
