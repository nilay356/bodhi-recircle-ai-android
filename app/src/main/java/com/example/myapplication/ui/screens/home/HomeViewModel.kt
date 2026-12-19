package com.example.myapplication.ui.screens.home

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.local.ScanHistory
import com.example.myapplication.data.local.ScanHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ScanHistoryRepository
) : ViewModel() {

    val allScans: Flow<List<ScanHistory>> = repository.getAllScans()

    val scanCount: Flow<Int> = repository.getScanCount()

    val averageEcoScore: Flow<Int> = allScans.map { scans ->
        if (scans.isEmpty()) 0
        else scans.map { it.ecoScore }.average().roundToInt()
    }

    val totalCO2Saved: Flow<Double> = allScans.map { scans ->
        // Estimate CO2 savings based on eco score
        scans.sumOf { scan ->
            when {
                scan.ecoScore >= 8 -> 2.5
                scan.ecoScore >= 6 -> 1.8
                scan.ecoScore >= 4 -> 1.0
                else -> 0.5
            }
        }
    }

    val recentScans: Flow<List<ScanHistory>> = allScans.map { scans ->
        scans.take(3) // Get latest 3 scans
    }
}