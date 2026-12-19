package com.example.myapplication.di

import android.content.Context
import com.example.myapplication.data.local.ScanDatabase
import com.example.myapplication.data.local.ScanHistoryDao
import com.example.myapplication.data.local.ScanHistoryRepository
import com.example.myapplication.data.local.UserStatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun provideScanDatabase(
        @ApplicationContext context: Context
    ): ScanDatabase {
        return ScanDatabase.getDatabase(context)
    }

    @Singleton
    @Provides
    fun provideScanHistoryDao(database: ScanDatabase): ScanHistoryDao {
        return database.scanHistoryDao()
    }

    @Singleton
    @Provides
    fun provideUserStatsDao(database: ScanDatabase): UserStatsDao {
        return database.userStatsDao()
    }

    @Singleton
    @Provides
    fun provideScanHistoryRepository(dao: ScanHistoryDao): ScanHistoryRepository {
        return ScanHistoryRepository(dao)
    }
}