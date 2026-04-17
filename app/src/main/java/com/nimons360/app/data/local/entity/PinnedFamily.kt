package com.nimons360.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pinned_family")
data class PinnedFamily(
    @PrimaryKey val id: String,
    val name: String,
    val relation: String
)
