package com.nimons360.app.data.local.dao

/**
 * Akses database lokal
 */
@Dao
interface FamilyDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(family: PinnedFamily)

    @Query("SELECT * FROM pinned_family")
    suspend fun getAll(): List<PinnedFamily>
}