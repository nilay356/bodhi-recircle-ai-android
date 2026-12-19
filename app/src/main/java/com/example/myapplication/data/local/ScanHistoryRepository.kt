package com.example.myapplication.data.local

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ScanHistoryRepository @Inject constructor(
    private val scanHistoryDao: ScanHistoryDao
) {
    fun getAllScans(): Flow<List<ScanHistory>> = scanHistoryDao.getAllScans()

    suspend fun insertScan(scan: ScanHistory): Long = scanHistoryDao.insertScan(scan)

    suspend fun updateScan(scan: ScanHistory) = scanHistoryDao.updateScan(scan)

    suspend fun getScanById(id: Int): ScanHistory? = scanHistoryDao.getScanById(id)

    fun getFavoriteScans(): Flow<List<ScanHistory>> = scanHistoryDao.getFavoriteScans()

    fun searchScans(query: String): Flow<List<ScanHistory>> = scanHistoryDao.searchScans(query)

    suspend fun deleteScan(scan: ScanHistory) = scanHistoryDao.deleteScan(scan)

    suspend fun deleteAllScans() = scanHistoryDao.deleteAllScans()

    fun getScanCount(): Flow<Int> = scanHistoryDao.getScanCount()

    suspend fun toggleFavorite(id: Int, isFavorite: Boolean) = scanHistoryDao.toggleFavorite(id, isFavorite)
}