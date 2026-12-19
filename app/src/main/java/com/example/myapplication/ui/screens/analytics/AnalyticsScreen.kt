package com.example.myapplication.ui.screens.analytics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.myapplication.data.local.Badge
import com.example.myapplication.data.local.GamificationManager
import com.example.myapplication.data.local.LevelInfo
import com.example.myapplication.data.local.ScanHistory
import com.example.myapplication.data.local.UserStats
import com.example.myapplication.ui.screens.result.DarkTheme
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(navController: NavHostController) {
    val viewModel: AnalyticsViewModel = hiltViewModel()
    val userStats by viewModel.userStats.collectAsState(initial = null)
    val allScans by viewModel.allScans.collectAsState(initial = emptyList())
    val badges by viewModel.badges.collectAsState(initial = emptyList())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkTheme.Background)
    ) {
        // Green gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkTheme.GreenPrimary,
                            DarkTheme.GreenLight.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 120.dp)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    Text(
                        "Analytics",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 30.sp
                    )
                    Text(
                        "Track your eco journey",
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 14.sp
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                // Level Card
                val stats = userStats
                if (stats != null) {
                    LevelCard(stats = stats)
                    Spacer(modifier = Modifier.height(20.dp))
                    StreakCard(stats = stats)
                    Spacer(modifier = Modifier.height(20.dp))
                    WeeklyChallengeCard(stats = stats)
                } else {
                    // Loading/Empty state
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🌱", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Scan your first item to start tracking!",
                                fontSize = 14.sp,
                                color = DarkTheme.TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Badges Section
                Text(
                    "🏅 Achievement Badges",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkTheme.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${badges.count { it.isUnlocked }}/${badges.size} unlocked",
                    fontSize = 13.sp,
                    color = DarkTheme.GreenLight
                )
                Spacer(modifier = Modifier.height(12.dp))
                BadgesGrid(badges = badges)

                Spacer(modifier = Modifier.height(24.dp))

                // Category Breakdown
                Text(
                    "📊 Waste Categories",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkTheme.TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                CategoryBreakdownCard(scans = allScans)

                Spacer(modifier = Modifier.height(24.dp))

                // Material Breakdown
                Text(
                    "♻️ Materials Scanned",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkTheme.TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                MaterialBreakdownCard(scans = allScans)

                Spacer(modifier = Modifier.height(24.dp))

                // Eco Score Trend
                Text(
                    "📈 Eco Score History",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkTheme.TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                EcoScoreTrendCard(scans = allScans)
            }
        }
    }
}

@Composable
fun LevelCard(stats: UserStats) {
    val levelInfo = GamificationManager.LEVELS[stats.level] ?: LevelInfo("Beginner", "🌱", 0)
    val nextLevelInfo = GamificationManager.LEVELS[stats.level + 1]
    val currentLevelXP = GamificationManager.LEVELS[stats.level]?.xpRequired ?: 0
    val nextLevelXP = nextLevelInfo?.xpRequired ?: (stats.xp + 100)
    val progress = if (nextLevelXP > currentLevelXP) {
        (stats.xp - currentLevelXP).toFloat() / (nextLevelXP - currentLevelXP)
    } else 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        border = BorderStroke(1.5.dp, DarkTheme.GreenLight.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(DarkTheme.GreenPrimary.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(DarkTheme.GreenPrimary.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(levelInfo.emoji, fontSize = 36.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Level ${stats.level}",
                        fontSize = 13.sp,
                        color = DarkTheme.GreenLight,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        levelInfo.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkTheme.TextPrimary
                    )
                    Text(
                        "${stats.xp} XP total",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTheme.GreenLight
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // XP Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(DarkTheme.Background)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(DarkTheme.GreenPrimary, DarkTheme.GreenLight)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${stats.xp - currentLevelXP} / ${nextLevelXP - currentLevelXP} XP",
                    fontSize = 11.sp,
                    color = DarkTheme.TextSecondary
                )
                if (nextLevelInfo != null) {
                    Text(
                        "Next: ${nextLevelInfo.name} ${nextLevelInfo.emoji}",
                        fontSize = 11.sp,
                        color = DarkTheme.GreenLight,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text("Max Level! 🎉", fontSize = 11.sp, color = DarkTheme.GreenLight)
                }
            }
        }
    }
}

@Composable
fun StreakCard(stats: UserStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        border = BorderStroke(1.dp, Color(0xFFFFA726).copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StreakStatItem("🔥", "${stats.currentStreak}", "Current\nStreak", Color(0xFFFFA726))

            Box(
                modifier = Modifier
                    .height(60.dp)
                    .width(1.dp)
                    .background(DarkTheme.TextSecondary.copy(alpha = 0.3f))
            )

            StreakStatItem("🏆", "${stats.longestStreak}", "Best\nStreak", DarkTheme.GreenLight)

            Box(
                modifier = Modifier
                    .height(60.dp)
                    .width(1.dp)
                    .background(DarkTheme.TextSecondary.copy(alpha = 0.3f))
            )

            StreakStatItem("📱", "${stats.totalScans}", "Total\nScans", DarkTheme.TextPrimary)
        }
    }
}

@Composable
fun StreakStatItem(emoji: String, value: String, label: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 32.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            value,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor
        )
        Text(
            label,
            fontSize = 10.sp,
            color = DarkTheme.TextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 14.sp
        )
    }
}

@Composable
fun WeeklyChallengeCard(stats: UserStats) {
    val progress = if (stats.weeklyChallengeTarget > 0) {
        stats.weeklyChallengeProgress.toFloat() / stats.weeklyChallengeTarget
    } else 0f
    val isCompleted = stats.weeklyChallengeProgress >= stats.weeklyChallengeTarget

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted)
                DarkTheme.GreenPrimary.copy(alpha = 0.2f)
            else
                DarkTheme.CardBackground
        ),
        border = BorderStroke(
            1.5.dp,
            if (isCompleted) DarkTheme.GreenLight.copy(alpha = 0.5f)
            else DarkTheme.GreenLight.copy(alpha = 0.25f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🎯", fontSize = 32.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Weekly Challenge",
                        fontSize = 12.sp,
                        color = DarkTheme.GreenLight,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (stats.weeklyChallenge.isBlank()) "Scan an item to start!"
                        else stats.weeklyChallenge,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTheme.TextPrimary
                    )
                }
                if (isCompleted) {
                    Surface(
                        color = DarkTheme.GreenLight.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            "✅ Done!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkTheme.GreenLight,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(DarkTheme.Background)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isCompleted)
                                Brush.horizontalGradient(listOf(DarkTheme.GreenLight, DarkTheme.GreenPrimary))
                            else
                                Brush.horizontalGradient(listOf(DarkTheme.GreenPrimary, DarkTheme.GreenLight))
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "${stats.weeklyChallengeProgress} / ${stats.weeklyChallengeTarget} completed",
                fontSize = 13.sp,
                color = DarkTheme.TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun BadgesGrid(badges: List<Badge>) {
    val unlockedFirst = badges.sortedByDescending { it.isUnlocked }

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(unlockedFirst) { badge ->
            BadgeCard(badge = badge)
        }
    }
}

@Composable
fun BadgeCard(badge: Badge) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .height(140.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (badge.isUnlocked)
                DarkTheme.CardBackground
            else
                DarkTheme.CardBackground.copy(alpha = 0.5f)
        ),
        border = BorderStroke(
            1.5.dp,
            if (badge.isUnlocked) DarkTheme.GreenLight.copy(alpha = 0.5f)
            else DarkTheme.TextSecondary.copy(alpha = 0.2f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (badge.isUnlocked) Modifier.background(
                        Brush.verticalGradient(
                            listOf(DarkTheme.GreenPrimary.copy(alpha = 0.1f), Color.Transparent)
                        )
                    ) else Modifier
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (badge.isUnlocked) badge.emoji else "🔒",
                fontSize = 36.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = badge.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (badge.isUnlocked) DarkTheme.TextPrimary else DarkTheme.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (badge.isUnlocked) "✅ Unlocked!" else badge.description,
                fontSize = 9.sp,
                color = if (badge.isUnlocked) DarkTheme.GreenLight else DarkTheme.TextSecondary.copy(alpha = 0.6f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp
            )
        }
    }
}

@Composable
fun CategoryBreakdownCard(scans: List<ScanHistory>) {
    val categoryMap = scans.groupBy { it.wasteCategory }.mapValues { it.value.size }
    val total = scans.size.coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (categoryMap.isEmpty()) {
                EmptyChartState("No category data yet")
            } else {
                categoryMap.entries.sortedByDescending { it.value }.forEach { (category, count) ->
                    val percentage = (count.toFloat() / total * 100).roundToInt()
                    val emoji = getCategoryEmoji(category)

                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "$emoji $category",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkTheme.TextPrimary,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "$count items ($percentage%)",
                                fontSize = 12.sp,
                                color = DarkTheme.GreenLight,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(DarkTheme.Background)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(count.toFloat() / total)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(DarkTheme.GreenPrimary, DarkTheme.GreenLight)
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MaterialBreakdownCard(scans: List<ScanHistory>) {
    val materialMap = scans.groupBy { it.material }.mapValues { it.value.size }
    val total = scans.size.coerceAtLeast(1)
    val colors = listOf(
        Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFFFFC107),
        Color(0xFFE91E63), Color(0xFF9C27B0), Color(0xFFFF5722),
        Color(0xFF00BCD4), Color(0xFF8BC34A)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (materialMap.isEmpty()) {
                EmptyChartState("No material data yet")
            } else {
                materialMap.entries.sortedByDescending { it.value }.forEachIndexed { index, (material, count) ->
                    val percentage = (count.toFloat() / total * 100).roundToInt()
                    val color = colors[index % colors.size]

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Color dot
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(color)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        // Material name
                        Text(
                            material,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkTheme.TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Count and percentage
                        Text(
                            "$count ($percentage%)",
                            fontSize = 12.sp,
                            color = color,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(DarkTheme.Background)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(count.toFloat() / total)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EcoScoreTrendCard(scans: List<ScanHistory>) {
    val recentScans = scans.take(10).reversed()
    val dateFormat = SimpleDateFormat("dd/MM", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (recentScans.isEmpty()) {
                EmptyChartState("No eco score data yet")
            } else {
                // Y-axis label
                Text(
                    "Score →",
                    fontSize = 10.sp,
                    color = DarkTheme.TextSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Bar Chart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    recentScans.forEach { scan ->
                        val barHeight = (scan.ecoScore * 12).coerceAtLeast(10)
                        val barColor = when {
                            scan.ecoScore >= 8 -> Color(0xFF4CAF50)
                            scan.ecoScore >= 6 -> Color(0xFF8BC34A)
                            scan.ecoScore >= 4 -> Color(0xFFFFC107)
                            else -> Color(0xFFEF5350)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Score label
                            Text(
                                "${scan.ecoScore}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = barColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            // Bar
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(barHeight.dp)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(barColor, barColor.copy(alpha = 0.6f))
                                        )
                                    )
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Date label
                            Text(
                                dateFormat.format(Date(scan.timestamp)),
                                fontSize = 8.sp,
                                color = DarkTheme.TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // X-axis label
                Text(
                    "← Recent scans",
                    fontSize = 10.sp,
                    color = DarkTheme.TextSecondary,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth(),
                    textAlign = TextAlign.End
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Average
                val average = recentScans.map { it.ecoScore }.average()
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = DarkTheme.GreenPrimary.copy(alpha = 0.15f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📊", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Average Score: ${String.format("%.1f", average)}/10",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkTheme.GreenLight
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyChartState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📊", fontSize = 36.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            message,
            fontSize = 14.sp,
            color = DarkTheme.TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

fun getCategoryEmoji(category: String): String {
    val lower = category.lowercase()
    return when {
        "electronic" in lower || "e-waste" in lower -> "🔌"
        "plastic" in lower -> "🧴"
        "paper" in lower -> "📄"
        "glass" in lower -> "🍾"
        "metal" in lower -> "🥫"
        "organic" in lower || "food" in lower -> "🍃"
        else -> "♻️"
    }
}