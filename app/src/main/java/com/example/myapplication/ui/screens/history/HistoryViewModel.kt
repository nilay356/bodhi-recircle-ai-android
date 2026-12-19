package com.example.myapplication.ui.screens.history

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.ScanHistory
import com.example.myapplication.data.local.ScanHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: ScanHistoryRepository
) : ViewModel() {

    val allScans: Flow<List<ScanHistory>> = repository.getAllScans()
    val scanCount: Flow<Int> = repository.getScanCount()
    val favoriteScans: Flow<List<ScanHistory>> = repository.getFavoriteScans()

    // Search
    val searchQuery = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val searchResults: Flow<List<ScanHistory>> = searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            repository.getAllScans()
        } else {
            repository.searchScans(query)
        }
    }

    // Filter mode
    val showFavoritesOnly = mutableStateOf(false)

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun toggleFavorite(scan: ScanHistory) {
        viewModelScope.launch {
            repository.toggleFavorite(scan.id, !scan.isFavorite)
        }
    }

    fun deleteScan(scan: ScanHistory) {
        viewModelScope.launch {
            repository.deleteScan(scan)
        }
    }

    fun deleteAllScans() {
        viewModelScope.launch {
            repository.deleteAllScans()
        }
    }
}