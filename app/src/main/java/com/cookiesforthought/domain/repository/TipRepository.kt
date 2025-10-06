package com.cookiesforthought.domain.repository

import com.cookiesforthought.domain.model.Tip
import com.cookiesforthought.domain.model.TipCategory
import kotlinx.coroutines.flow.Flow

interface TipRepository {
    fun observe(category: TipCategory): Flow<List<Tip>>
    suspend fun seedIfEmpty()
}
