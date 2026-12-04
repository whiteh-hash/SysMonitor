package com.whitehhash.sysmonitor.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [MetricSnapshot::class],
    version = 1,
    exportSchema = false
)
abstract class SysMonitorDatabase : RoomDatabase() {
    abstract fun metricSnapshotDao(): MetricSnapshotDao
}
