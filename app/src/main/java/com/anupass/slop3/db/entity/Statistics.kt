package com.anupass.slop3.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tracks statistics about blocked/filtered content.
 */
@Entity(tableName = "statistics")
data class Statistics(
    @PrimaryKey val id: Int = 1,
    val reelsBlocked: Int = 0,
    val exploreIntercepted: Int = 0,
    val scrollPrevented: Int = 0
)
