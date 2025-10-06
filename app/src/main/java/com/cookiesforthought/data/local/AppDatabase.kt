package com.cookiesforthought.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cookiesforthought.data.dao.BuildingDao
import com.cookiesforthought.data.dao.SessionDao
import com.cookiesforthought.data.dao.TipDao
import com.cookiesforthought.data.dao.WalletDao
import com.cookiesforthought.data.dao.AchievementDao
import com.cookiesforthought.data.entities.BuildingEntity
import com.cookiesforthought.data.entities.SessionEntity
import com.cookiesforthought.data.entities.TipEntity
import com.cookiesforthought.data.entities.WalletEntity
import com.cookiesforthought.data.entities.AchievementEntity

@Database(
    entities = [
        BuildingEntity::class,
        SessionEntity::class,
        TipEntity::class,
        WalletEntity::class,
        AchievementEntity::class,
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun buildingDao(): BuildingDao
    abstract fun sessionDao(): SessionDao
    abstract fun tipDao(): TipDao
    abstract fun walletDao(): WalletDao


    abstract fun achievementDao(): AchievementDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "cookies_for_thought.db"
            )
                .addMigrations(MIGRATION_1_2) // migra sin borrar datos
                .build()

        // Crea la tabla achievements al migrar desde v1
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `achievements`(
                        `id` INTEGER NOT NULL,
                        `type` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `threshold` INTEGER NOT NULL,
                        `unlocked` INTEGER NOT NULL,
                        `unlockedAt` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
