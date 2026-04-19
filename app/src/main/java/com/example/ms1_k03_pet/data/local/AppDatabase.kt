package com.example.ms1_k03_pet.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PinnedFamilyManager::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pinnedFamilyDao(): PinnedFamilyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nimons360_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}