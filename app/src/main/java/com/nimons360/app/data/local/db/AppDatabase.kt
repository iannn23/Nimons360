package com.nimons360.app.data.local.db
import com.nimons360.app.data.local.dao.FamilyDao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nimons360.app.data.local.entity.PinnedFamily

@Database(entities = [PinnedFamily::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun familyDao(): FamilyDao
}