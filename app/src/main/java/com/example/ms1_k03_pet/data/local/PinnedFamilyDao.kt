package com.example.ms1_k03_pet.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PinnedFamilyDao {

    @Query("SELECT * FROM pinned_families")
    fun getAllPinned(): Flow<List<PinnedFamilyManager>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun pinFamily(family: PinnedFamilyManager)

    @Delete
    suspend fun unpinFamily(family: PinnedFamilyManager)

    @Query("SELECT EXISTS(SELECT 1 FROM pinned_families WHERE familyId = :familyId)")
    suspend fun isPinned(familyId: Int): Boolean
}