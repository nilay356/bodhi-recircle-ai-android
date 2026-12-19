package com.example.myapplication.ui.screens.scanner

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.ScanHistoryRepository
import com.example.myapplication.data.remote.model.NvidiaRepository
import com.example.myapplication.data.remote.model.ScanResult
import com.example.myapplication.utils.WidgetUpdater
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val nvidiaRepository: NvidiaRepository,
    private val scanHistoryRepository: ScanHistoryRepository
) : ViewModel() {

    private val _scanResult = mutableStateOf<ScanResult?>(null)
    val scanResult = _scanResult

    private val _isLoading = mutableStateOf(false)
    val isLoading = _isLoading

    private val _navigationEvent = mutableStateOf<ScanResult?>(null)
    val navigationEvent = _navigationEvent

    fun analyzeImage(context: Context, imageUri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true

                val result = nvidiaRepository.analyzeImage(context, imageUri)

                // Update widget after successful scan
                updateWidget(context)

                withContext(Dispatchers.Main) {
                    Log.d("SCAN_RESULT", result.toString())
                    _scanResult.value = result
                    _navigationEvent.value = result
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.e("SCAN_ERROR", e.message ?: "Unknown error")
                    _isLoading.value = false
                }
            }
        }
    }

    private suspend fun updateWidget(context: Context) {
        try {
            val allScans = scanHistoryRepository.getAllScans().first()
            val scanCount = allScans.size
            val avgEcoScore = if (allScans.isNotEmpty()) {
                allScans.map { it.ecoScore }.average().roundToInt()
            } else 0
            val co2Saved = allScans.sumOf { scan ->
                when {
                    scan.ecoScore >= 8 -> 2.5
                    scan.ecoScore >= 6 -> 1.8
                    scan.ecoScore >= 4 -> 1.0
                    else -> 0.5
                }
            }.toFloat()

            WidgetUpdater.updateWidget(context, scanCount, avgEcoScore, co2Saved)
            Log.d("WIDGET", "✅ Widget updated: scans=$scanCount, score=$avgEcoScore, co2=$co2Saved")
        } catch (e: Exception) {
            Log.e("WIDGET", "❌ Widget update failed: ${e.message}")
        }
    }

    fun clearNavigationEvent() {
        _navigationEvent.value = null
    }
}