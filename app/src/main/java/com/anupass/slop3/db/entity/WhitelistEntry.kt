package com.anupass.slop3.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * An Instagram username that is always allowed through the Explore filter.
 */
@Entity(tableName = "whitelist")
data class WhitelistEntry(
    @PrimaryKey val username: String
)
