package com.whitehhash.sysmonitor.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MetricSnapshotDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: MetricSnapshot)

    @Query("SELECT * FROM metric_snapshots ORDER BY capturedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 20): Flow<List<MetricSnapshot>>

    @Query("DELETE FROM metric_snapshots WHERE capturedAt < :cutoff")
    suspend fun deleteOlderThan(cutoff: Long)
}
