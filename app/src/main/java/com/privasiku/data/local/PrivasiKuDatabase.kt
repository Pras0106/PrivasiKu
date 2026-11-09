package com.privasiku.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.privasiku.core.security.SecurityUtils
import com.privasiku.data.local.dao.AuditHistoryDao
import com.privasiku.data.local.dao.PdpQuizResultDao
import com.privasiku.data.local.entity.AuditRecordEntity
import com.privasiku.data.local.entity.PdpQuizResultEntity
import net.sqlcipher.database.SupportFactory

@Database(
    entities = [
        AuditRecordEntity::class,
        PdpQuizResultEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PrivasiKuDatabase : RoomDatabase() {

    abstract fun auditHistoryDao(): AuditHistoryDao
    abstract fun pdpQuizResultDao(): PdpQuizResultDao

    companion object {
        private const val DB_NAME = "privasiku_encrypted.db"

        @Volatile
        private var INSTANCE: PrivasiKuDatabase? = null

        fun getInstance(context: Context): PrivasiKuDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildEncryptedDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildEncryptedDatabase(context: Context): PrivasiKuDatabase {
            // Retrieve or generate 256-bit passphrase stored inside EncryptedSharedPreferences
            val passphrase = SecurityUtils.getOrCreateDatabasePassphrase(context.applicationContext)
            val factory = SupportFactory(passphrase)

            return Room.databaseBuilder(
                context.applicationContext,
                PrivasiKuDatabase::class.java,
                DB_NAME
            )
                .openHelperFactory(factory)
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}
