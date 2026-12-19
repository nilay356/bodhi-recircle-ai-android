package com.example.myapplication.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.ScanHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: ScanHistoryRepository
) : ViewModel() {

    val scanCount: Flow<Int> = repository.getScanCount()

    fun clearAllData() {
        viewModelScope.launch {
            repository.deleteAllScans()
        }
    }
}