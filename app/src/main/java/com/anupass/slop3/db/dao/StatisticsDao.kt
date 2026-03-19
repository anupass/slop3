package com.anupass.slop3.db.dao

import androidx.room.*
import com.anupass.slop3.db.entity.Statistics
import kotlinx.coroutines.flow.Flow

@Dao
interface StatisticsDao {
    @Query("SELECT * FROM statistics WHERE id = 1")
    fun observe(): Flow<Statistics?>

    @Query("SELECT * FROM statistics WHERE id = 1")
    suspend fun get(): Statistics?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(statistics: Statistics)

    @Query("DELETE FROM statistics")
    suspend fun clear()
}
