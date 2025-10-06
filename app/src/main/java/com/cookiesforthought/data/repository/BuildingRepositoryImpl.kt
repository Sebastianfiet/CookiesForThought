package com.cookiesforthought.data.repository

import com.cookiesforthought.data.dao.BuildingDao
import com.cookiesforthought.domain.model.Building
import com.cookiesforthought.domain.repository.BuildingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BuildingRepositoryImpl(
    private val buildingDao: BuildingDao
) : BuildingRepository {

    override fun observeAll(): Flow<List<Building>> =
        buildingDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun incrementOwned(buildingId: Int, delta: Int) {
        buildingDao.incrementOwned(buildingId, delta)
    }
}
