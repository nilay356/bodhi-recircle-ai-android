package com.example.myapplication.data.local

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

data class Badge(
    val id: String,
    val name: String,
    val description: String,
    val emoji: String,
    val isUnlocked: Boolean = false,
    val unlockedDate: String = ""
)

data class WeeklyChallenge(
    val title: String,
    val description: String,
    val target: Int,
    val emoji: String
)

data class LevelInfo(
    val name: String,
    val emoji: String,
    val xpRequired: Int
)

@Singleton
class GamificationManager @Inject constructor(
    private val userStatsDao: UserStatsDao
) {
    private val gson = Gson()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    companion object {
        val LEVELS = mapOf(
            1 to LevelInfo("Beginner", "🌱", 0),
            2 to LevelInfo("Learner", "🌿", 50),
            3 to LevelInfo("Explorer", "🍀", 150),
            4 to LevelInfo("Advocate", "🌳", 300),
            5 to LevelInfo("Expert", "⭐", 500),
            6 to LevelInfo("Champion", "🏆", 800),
            7 to LevelInfo("Master", "👑", 1200),
            8 to LevelInfo("Legend", "💎", 2000)
        )

        val ALL_BADGES = listOf(
            Badge(
                "first_scan",
                "First Scan",
                "Complete your first scan",
                "📱"
            ),
            Badge(
                "five_scans",
                "Getting Started",
                "Complete 5 scans",
                "🎯"
            ),
            Badge(
                "ten_scans",
                "Dedicated",
                "Complete 10 scans",
                "🔟"
            ),
            Badge(
                "twenty_five_scans",
                "Enthusiast",
                "Complete 25 scans",
                "🌟"
            ),
            Badge(
                "fifty_scans",
                "Warrior",
                "Complete 50 scans",
                "⚔️"
            ),
            Badge(
                "hundred_scans",
                "Legend",
                "Complete 100 scans",
                "🏆"
            ),
            Badge(
                "streak_3",
                "On Fire",
                "3 day streak",
                "🔥"
            ),
            Badge(
                "streak_7",
                "Week Warrior",
                "7 day streak",
                "💪"
            ),
            Badge(
                "streak_30",
                "Monthly Master",
                "30 day streak",
                "🗓️"
            ),
            Badge(
                "high_eco",
                "Eco Champion",
                "Score 9+ eco",
                "🌍"
            ),
            Badge(
                "night_scanner",
                "Night Owl",
                "Scan after midnight",
                "🦉"
            ),
            Badge(
                "weekend_scanner",
                "Weekend Hero",
                "Scan on weekend",
                "🎉"
            ),
            Badge(
                "challenge_complete",
                "Challenger",
                "Complete a challenge",
                "🎯"
            )
        )

        val WEEKLY_CHALLENGES = listOf(
            WeeklyChallenge(
                "Scan 5 Items",
                "Scan 5 waste items this week",
                5,
                "📱"
            ),
            WeeklyChallenge(
                "Eco Explorer",
                "Scan 3 different items",
                3,
                "🔍"
            ),
            WeeklyChallenge(
                "Green Guardian",
                "Scan 7 items this week",
                7,
                "🌿"
            ),
            WeeklyChallenge(
                "Recycle Hero",
                "Scan 10 items this week",
                10,
                "♻️"
            ),
            WeeklyChallenge(
                "Daily Scanner",
                "Scan 1 item for 5 days",
                5,
                "📅"
            )
        )
    }

    suspend fun initializeIfNeeded() {
        val existing = userStatsDao.getUserStatsOnce()
        if (existing == null) {
            Log.d("GAMIFICATION", "Initializing user stats...")
            val weekStart = getWeekStartDate()
            val challenge = WEEKLY_CHALLENGES.random()
            val initialBadges = ALL_BADGES.map { it.copy(isUnlocked = false) }

            val stats = UserStats(
                id = 1,
                totalScans = 0,
                currentStreak = 0,
                longestStreak = 0,
                lastScanDate = "",
                level = 1,
                xp = 0,
                badgesJson = gson.toJson(initialBadges),
                weeklyChallenge = challenge.title,
                weeklyChallengeProgress = 0,
                weeklyChallengeTarget = challenge.target,
                weekStartDate = weekStart
            )
            userStatsDao.insertOrUpdate(stats)
            Log.d("GAMIFICATION", "User stats initialized with challenge: ${challenge.title}")
        }
    }

    suspend fun onScanCompleted(ecoScore: Int, wasteCategory: String) {
        // Make sure stats exist
        initializeIfNeeded()

        var stats = userStatsDao.getUserStatsOnce() ?: return
        Log.d("GAMIFICATION", "Before update: Scans=${stats.totalScans}, Streak=${stats.currentStreak}, Level=${stats.level}, XP=${stats.xp}")

        val today = dateFormat.format(Date())
        val newTotalScans = stats.totalScans + 1

        // Update streak
        val newStreak = calculateStreak(stats.lastScanDate, stats.currentStreak, today)
        val newLongestStreak = maxOf(stats.longestStreak, newStreak)

        // Update XP
        val xpGained = calculateXP(ecoScore)
        val newXp = stats.xp + xpGained

        // Update level
        val newLevel = calculateLevel(newXp)

        // Update weekly challenge
        val weekStart = getWeekStartDate()
        var challenge = stats.weeklyChallenge
        var challengeProgress = stats.weeklyChallengeProgress
        var challengeTarget = stats.weeklyChallengeTarget

        if (stats.weekStartDate != weekStart || challenge.isBlank()) {
            val randomChallenge = WEEKLY_CHALLENGES.random()
            challenge = randomChallenge.title
            challengeProgress = 1
            challengeTarget = randomChallenge.target
            Log.d("GAMIFICATION", "New weekly challenge: $challenge")
        } else {
            challengeProgress += 1
        }

        // Check badges
        val currentBadges = parseBadges(stats.badgesJson)
        var updatedBadges = checkBadges(currentBadges, newTotalScans, newStreak, ecoScore)

        // Check if weekly challenge completed
        if (challengeProgress >= challengeTarget) {
            updatedBadges = unlockBadge(updatedBadges, "challenge_complete")
            Log.d("GAMIFICATION", "Weekly challenge completed!")
        }

        val updatedStats = stats.copy(
            totalScans = newTotalScans,
            currentStreak = newStreak,
            longestStreak = newLongestStreak,
            lastScanDate = today,
            level = newLevel,
            xp = newXp,
            badgesJson = gson.toJson(updatedBadges),
            weeklyChallenge = challenge,
            weeklyChallengeProgress = challengeProgress,
            weeklyChallengeTarget = challengeTarget,
            weekStartDate = weekStart
        )

        userStatsDao.insertOrUpdate(updatedStats)

        val unlockedCount = updatedBadges.count { it.isUnlocked }
        Log.d("GAMIFICATION", "After update: Scans=$newTotalScans, Streak=$newStreak, Level=$newLevel, XP=$newXp, Badges=$unlockedCount")
    }

    private fun calculateStreak(lastScanDate: String, currentStreak: Int, today: String): Int {
        if (lastScanDate.isEmpty()) return 1

        return try {
            val lastDate = dateFormat.parse(lastScanDate)
            val todayDate = dateFormat.parse(today)
            val diffInDays = ((todayDate!!.time - lastDate!!.time) / (1000 * 60 * 60 * 24)).toInt()

            when (diffInDays) {
                0 -> currentStreak
                1 -> currentStreak + 1
                else -> 1
            }
        } catch (e: Exception) {
            1
        }
    }

    private fun calculateXP(ecoScore: Int): Int {
        return 10 + (ecoScore * 3)
    }

    private fun calculateLevel(xp: Int): Int {
        var level = 1
        for ((lvl, info) in LEVELS) {
            if (xp >= info.xpRequired) {
                level = lvl
            }
        }
        return level
    }

    private fun parseBadges(json: String): List<Badge> {
        return try {
            if (json.isBlank() || json == "[]") {
                ALL_BADGES.map { it.copy(isUnlocked = false) }
            } else {
                val type = object : TypeToken<List<Badge>>() {}.type
                val parsed = gson.fromJson<List<Badge>>(json, type)
                if (parsed.isNullOrEmpty()) ALL_BADGES.map { it.copy(isUnlocked = false) }
                else parsed
            }
        } catch (e: Exception) {
            Log.e("GAMIFICATION", "Failed to parse badges: ${e.message}")
            ALL_BADGES.map { it.copy(isUnlocked = false) }
        }
    }

    private fun checkBadges(
        badges: List<Badge>,
        totalScans: Int,
        streak: Int,
        ecoScore: Int
    ): List<Badge> {
        var updated = badges.toMutableList()

        if (totalScans >= 1) updated = unlockBadge(updated, "first_scan").toMutableList()
        if (totalScans >= 5) updated = unlockBadge(updated, "five_scans").toMutableList()
        if (totalScans >= 10) updated = unlockBadge(updated, "ten_scans").toMutableList()
        if (totalScans >= 25) updated = unlockBadge(updated, "twenty_five_scans").toMutableList()
        if (totalScans >= 50) updated = unlockBadge(updated, "fifty_scans").toMutableList()
        if (totalScans >= 100) updated = unlockBadge(updated, "hundred_scans").toMutableList()

        if (streak >= 3) updated = unlockBadge(updated, "streak_3").toMutableList()
        if (streak >= 7) updated = unlockBadge(updated, "streak_7").toMutableList()
        if (streak >= 30) updated = unlockBadge(updated, "streak_30").toMutableList()

        if (ecoScore >= 9) updated = unlockBadge(updated, "high_eco").toMutableList()

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (hour in 0..5) updated = unlockBadge(updated, "night_scanner").toMutableList()

        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
            updated = unlockBadge(updated, "weekend_scanner").toMutableList()
        }

        return updated
    }

    private fun unlockBadge(badges: List<Badge>, badgeId: String): List<Badge> {
        val today = dateFormat.format(Date())
        return badges.map { badge ->
            if (badge.id == badgeId && !badge.isUnlocked) {
                Log.d("GAMIFICATION", "Badge unlocked: ${badge.name}")
                badge.copy(isUnlocked = true, unlockedDate = today)
            } else badge
        }
    }

    private fun getWeekStartDate(): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        return dateFormat.format(cal.time)
    }
}