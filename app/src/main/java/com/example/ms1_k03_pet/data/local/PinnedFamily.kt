package com.example.ms1_k03_pet.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pinned_families")
data class PinnedFamily(
    @PrimaryKey val familyId: Int,
    val familyName: String,
    val iconUrl: String
)