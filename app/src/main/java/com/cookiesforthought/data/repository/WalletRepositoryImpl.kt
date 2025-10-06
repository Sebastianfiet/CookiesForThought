package com.cookiesforthought.data.repository

import androidx.room.withTransaction
import com.cookiesforthought.data.dao.WalletDao
import com.cookiesforthought.data.entities.WalletEntity
import com.cookiesforthought.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class WalletRepositoryImpl(
    private val db: androidx.room.RoomDatabase,
    private val walletDao: WalletDao
) : WalletRepository {

    override val currentCookies: Flow<Long> =
        walletDao.observe().map { it?.currentCookies ?: 0L }

    override val totalCookies: Flow<Long> =
        walletDao.observe().map { it?.totalCookies ?: 0L }

    override suspend fun ensureExists() {
        if (walletDao.get() == null) {
            walletDao.upsert(WalletEntity(currentCookies = 0, totalCookies = 0))
        }
    }

    override suspend fun addToCurrent(delta: Long) {
        db.withTransaction { walletDao.addToCurrent(delta) }
    }

    override suspend fun addToTotal(delta: Long) {
        db.withTransaction { walletDao.addToTotal(delta) }
    }

    /**
     * Intenta gastar [amount] cookies del saldo actual.
     * @return true si se realizó el gasto; false si no había saldo suficiente.
     */
    override suspend fun spend(amount: Long): Boolean {
        val cur = currentCookies.first()
        if (cur < amount) return false
        addToCurrent(-amount)
        return true
    }
}
