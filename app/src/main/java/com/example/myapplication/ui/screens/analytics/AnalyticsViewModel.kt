package com.example.myapplication.ui.screens.analytics

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.local.Badge
import com.example.myapplication.data.local.GamificationManager
import com.example.myapplication.data.local.ScanHistory
import com.example.myapplication.data.local.ScanHistoryRepository
import com.example.myapplication.data.local.UserStats
import com.example.myapplication.data.local.UserStatsDao
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.collections.map

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val scanHistoryRepository: ScanHistoryRepository,
    private val userStatsDao: UserStatsDao
) : ViewModel() {

    val userStats: Flow<UserStats?> = userStatsDao.getUserStats()
    val allScans: Flow<List<ScanHistory>> = scanHistoryRepository.getAllScans()

    val badges: Flow<List<Badge>> = userStats.map { stats ->
        if (stats != null && stats.badgesJson.isNotBlank() && stats.badgesJson != "[]") {
            try {
                val type = object : TypeToken<List<Badge>>() {}.type
                val parsed = Gson().fromJson<List<Badge>>(stats.badgesJson, type)
                if (parsed.isNullOrEmpty()) GamificationManager.ALL_BADGES
                else parsed
            } catch (e: Exception) {
                GamificationManager.ALL_BADGES
            }
        } else {
            GamificationManager.ALL_BADGES.map { it.copy(isUnlocked = false) }
        }
    }
}