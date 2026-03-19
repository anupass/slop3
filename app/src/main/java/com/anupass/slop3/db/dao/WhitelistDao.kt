package com.anupass.slop3.db.dao

import androidx.room.*
import com.anupass.slop3.db.entity.WhitelistEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface WhitelistDao {
    @Query("SELECT * FROM whitelist ORDER BY username ASC")
    fun observeAll(): Flow<List<WhitelistEntry>>

    @Query("SELECT * FROM whitelist ORDER BY username ASC")
    suspend fun getAll(): List<WhitelistEntry>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: WhitelistEntry): Long

    @Delete
    suspend fun delete(entry: WhitelistEntry)
}
