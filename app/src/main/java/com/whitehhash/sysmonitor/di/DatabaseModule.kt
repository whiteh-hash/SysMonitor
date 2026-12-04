package com.whitehhash.sysmonitor.di

import android.content.Context
import androidx.room.Room
import com.whitehhash.sysmonitor.data.MetricSnapshotDao
import com.whitehhash.sysmonitor.data.SysMonitorDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SysMonitorDatabase =
        Room.databaseBuilder(
            context,
            SysMonitorDatabase::class.java,
            "sysmonitor.db"
        ).build()

    @Provides
    fun provideMetricSnapshotDao(database: SysMonitorDatabase): MetricSnapshotDao =
        database.metricSnapshotDao()
}
