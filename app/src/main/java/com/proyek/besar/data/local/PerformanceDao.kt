package com.proyek.besar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PerformanceDao {
    @Insert
    suspend fun insert(snapshot: PerformanceSnapshot)

    @Query("SELECT * FROM performance_snapshots ORDER BY timestampMs DESC LIMIT 10")
    fun observeRecent(): Flow<List<PerformanceSnapshot>>

    @Query("DELETE FROM performance_snapshots WHERE id NOT IN (SELECT id FROM performance_snapshots ORDER BY timestampMs DESC LIMIT 50)")
    suspend fun pruneOld()

    @Query("DELETE FROM performance_snapshots")
    suspend fun clearAll()
}
