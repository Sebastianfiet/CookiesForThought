package com.cookiesforthought.core

import android.content.Context
import com.cookiesforthought.data.local.AppDatabase
import com.cookiesforthought.data.local.SeedData
import com.cookiesforthought.data.local.SettingsDataStore
import com.cookiesforthought.data.repository.*
import com.cookiesforthought.domain.repository.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppModule {

    // --- Base de datos ---
    lateinit var db: AppDatabase
        private set

    // --- DataStore de ajustes (sonido/vibración, etc.) ---
    lateinit var settings: SettingsDataStore
        private set

    // --- Repos accesibles globalmente ---
    lateinit var walletRepository: WalletRepository
        private set
    lateinit var buildingRepository: BuildingRepository
        private set
    lateinit var sessionRepository: SessionRepository
        private set
    lateinit var tipRepository: TipRepository
        private set
    lateinit var achievementRepository: AchievementRepository
        private set

    // --- Configuración de economía / balance ---
    object EconomyConfig {
        // Producción base sin edificios (galletas/min)
        const val BASE_CPM = 1.0

        // Encarecimiento de edificios (lo usaremos en la tienda)
        const val GAMMA = 1.15

        // Multiplicador del modo Extremo según minutos objetivo (cap 2.5x)
        fun extremeMultiplier(targetMinutes: Int): Double {
            val m = 1.0 + 0.01 * targetMinutes
            return m.coerceAtMost(2.5)
        }
    }

    /**
     * Inicializa DB, repos y DataStore. Idempotente.
     */
    suspend fun init(context: Context) {
        if (this::db.isInitialized) return

        // DB
        db = AppDatabase.build(context)

        // Repos
        walletRepository = WalletRepositoryImpl(db, db.walletDao())
        buildingRepository = BuildingRepositoryImpl(db.buildingDao())
        sessionRepository = SessionRepositoryImpl(db.sessionDao())
        tipRepository = TipRepositoryImpl(db.tipDao())
        achievementRepository = AchievementRepositoryImpl(db.achievementDao())

        // DataStore (ajustes)
        settings = SettingsDataStore(context)

        // Seed inicial (primera ejecución) + asegurar seeds de tips/achievements
        withContext(Dispatchers.IO) {
            val wallet = db.walletDao().get()
            if (wallet == null) {
                db.walletDao().upsert(SeedData.wallet)
                db.buildingDao().insertAll(SeedData.buildings)
                db.tipDao().insertAll(SeedData.tips)
                // achievements los gestiona ensureSeed(), pero si quieres insertar “duro”:
                // db.achievementDao().insertAll(SeedData.achievements)
            }

            // Asegurar semillas idempotentes
            tipRepository.seedIfEmpty()

            achievementRepository.ensureSeed()

        }
    }
}
