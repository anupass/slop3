package com.anupass.slop3.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.anupass.slop3.db.dao.SettingsDao
import com.anupass.slop3.db.dao.StatisticsDao
import com.anupass.slop3.db.dao.WhitelistDao
import com.anupass.slop3.db.entity.Settings
import com.anupass.slop3.db.entity.Statistics
import com.anupass.slop3.db.entity.WhitelistEntry

@Database(
    entities = [Settings::class, Statistics::class, WhitelistEntry::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsDao
    abstract fun statisticsDao(): StatisticsDao
    abstract fun whitelistDao(): WhitelistDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "slop3.db"
                ).build().also { INSTANCE = it }
            }
    }
}
