package com.example.myapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey
    val id: Int = 1,
    val totalScans: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastScanDate: String = "",
    val level: Int = 1,
    val xp: Int = 0,
    val badgesJson: String = "[]",
    val weeklyChallenge: String = "",
    val weeklyChallengeProgress: Int = 0,
    val weeklyChallengeTarget: Int = 5,
    val weekStartDate: String = ""
)