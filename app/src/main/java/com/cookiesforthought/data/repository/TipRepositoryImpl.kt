package com.cookiesforthought.data.repository

import com.cookiesforthought.data.dao.TipDao
import com.cookiesforthought.data.entities.TipEntity
import com.cookiesforthought.data.local.SeedData
//import com.cookiesforthought.data.repository.Mappers.toDomain
import com.cookiesforthought.domain.model.Tip
import com.cookiesforthought.domain.model.TipCategory
import com.cookiesforthought.domain.repository.TipRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TipRepositoryImpl(
    private val dao: TipDao
) : TipRepository {

    override fun observe(category: TipCategory): Flow<List<Tip>> =
        dao.observeByCategory(category.name)        // TipDao espera String, usamos el enum.name
            .map { list -> list.map(TipEntity::toDomain) }

    override suspend fun seedIfEmpty() {
        if (dao.count() == 0L) {
            // SeedData.tips debe ser List<TipEntity>
            dao.insertAll(SeedData.tips)
        }
    }
}
