package com.anupass.slop3.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores user preferences for the content filter.
 */
@Entity(tableName = "settings")
data class Settings(
    @PrimaryKey val id: Int = 1,
    val blockReels: Boolean = true,
    val filterExplore: Boolean = true,
    val disableReelScroll: Boolean = true
)
