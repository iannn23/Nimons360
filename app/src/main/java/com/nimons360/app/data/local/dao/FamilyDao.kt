package com.nimons360.app.data.local.dao

import androidx.room.*
import com.nimons360.app.data.local.entity.PinnedFamily
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(family: PinnedFamily)

    @Delete
    suspend fun delete(family: PinnedFamily)

    @Query("SELECT * FROM pinned_family")
    fun getAllPinned(): Flow<List<PinnedFamily>>

    @Query("SELECT EXISTS(SELECT * FROM pinned_family WHERE id = :id)")
    suspend fun isPinned(id: Int): Boolean
}
