package com.example.myapplication.ui.screens.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.myapplication.data.local.ScanHistory
import com.example.myapplication.data.remote.model.ScanResult
import com.example.myapplication.ui.screens.result.DarkTheme
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

// Daily tips list
private val ecoTips = listOf(
    "💡 Recycling one aluminum can saves enough energy to run a TV for 3 hours!",
    "🌊 A single reusable water bottle can save 156 plastic bottles per year.",
    "🌳 One tree absorbs about 22 kg of CO₂ per year. Plant one today!",
    "♻️ Recycling one ton of paper saves 17 trees and 7,000 gallons of water.",
    "🔋 Rechargeable batteries can be reused 500+ times, reducing e-waste significantly.",
    "🛍️ A reusable shopping bag can replace 700 plastic bags over its lifetime.",
    "🍃 Composting food waste reduces methane emissions from landfills by up to 50%.",
    "💧 Fixing a leaky faucet can save up to 11,000 liters of water per year.",
    "🌡️ Lowering your thermostat by 1°C can reduce heating bills by 10%.",
    "🚲 Cycling instead of driving for short trips can save 0.9 kg of CO₂ per trip.",
    "📱 Recycling old phones recovers valuable metals like gold, silver, and platinum.",
    "🧴 One recycled plastic bottle saves enough energy to power a light bulb for 6 hours.",
    "🥫 Steel cans are 100% recyclable and can be recycled indefinitely without losing quality.",
    "👕 Donating clothes reduces textile waste - the average person throws away 37 kg of clothes yearly.",
    "🌿 Indoor plants can improve air quality by removing up to 87% of air toxins in 24 hours.",
    "🍽️ Reducing food waste by 50% could save 1.5 billion tons of CO₂ annually.",
    "📦 Cardboard can be recycled up to 7 times before the fibers become too short.",
    "🔌 Unplugging electronics when not in use can save up to 10% on your electricity bill.",
    "🥛 Glass can be recycled endlessly without any loss in quality or purity.",
    "🌍 If everyone recycled just one more item per day, we'd save millions of tons of waste yearly."
)

@Composable
fun HomeScreen(navController: NavHostController) {
    val viewModel: HomeViewModel = hiltViewModel()
    val scanCount by viewModel.scanCount.collectAsState(initial = 0)
    val averageEcoScore by viewModel.averageEcoScore.collectAsState(initial = 0)
    val totalCO2Saved by viewModel.totalCO2Saved.collectAsState(initial = 0.0)
    val recentScans by viewModel.recentScans.collectAsState(initial = emptyList())

    // Get daily tip based on day of year (changes every day)
    val dailyTip = remember {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        ecoTips[dayOfYear % ecoTips.size]
    }

    HomeScreenContent(
        navController = navController,
        scanCount = scanCount,
        averageEcoScore = averageEcoScore,
        totalCO2Saved = totalCO2Saved,
        recentScans = recentScans,
        dailyTip = dailyTip
    )
}

@Composable
fun HomeScreenContent(
    navController: NavHostController,
    scanCount: Int,
    averageEcoScore: Int,
    totalCO2Saved: Double,
    recentScans: List<ScanHistory>,
    dailyTip: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkTheme.Background)
    ) {
        // Top Green Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkTheme.GreenPrimary,
                            DarkTheme.GreenLight.copy(alpha = 0.7f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 50.dp, bottom = 120.dp)
        ) {
            // Welcome Section
            WelcomeSection()

            Spacer(modifier = Modifier.height(24.dp))

            // Live Impact Stats Row
            LiveImpactStatsRow(
                scanCount = scanCount,
                totalCO2Saved = totalCO2Saved,
                averageEcoScore = averageEcoScore
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Actions
            QuickActionsSection(
                onScanClicked = { navController.navigate("scanner") },
                onHistoryClicked = { navController.navigate("history") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Eco Score Progress Card
            EcoScoreProgressCard(
                scanCount = scanCount,
                averageEcoScore = averageEcoScore,
                totalCO2Saved = totalCO2Saved
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Daily Tip Card
            DailyTipCard(tip = dailyTip)

            Spacer(modifier = Modifier.height(20.dp))

            // Recent Activity
            RecentScansCard(
                recentScans = recentScans,
                onScanClicked = { navController.navigate("scanner") },
                onViewAllClicked = { navController.navigate("history") },
                onScanItemClicked = { scan ->
                    val result = ScanResult(
                        itemName = scan.itemName,
                        material = scan.material,
                        wasteCategory = scan.wasteCategory,
                        environmentalImpact = scan.environmentalImpact,
                        decompositionTime = scan.decompositionTime,
                        recyclingInstructions = scan.recyclingInstructions,
                        reuseIdeas = scan.reuseIdeas,
                        carbonSavings = scan.carbonSavings,
                        ecoScore = scan.ecoScore
                    )
                    val resultJson = Gson().toJson(result)
                    val encodedJson = java.net.URLEncoder.encode(resultJson, "UTF-8")
                    navController.navigate("result/$encodedJson")
                }
            )

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun WelcomeSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hello, Eco Warrior! 👋",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Let's make the world greener",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        // Profile Avatar
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.2f),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("🌱", fontSize = 24.sp)
            }
        }
    }
}

@Composable
fun LiveImpactStatsRow(
    scanCount: Int,
    totalCO2Saved: Double,
    averageEcoScore: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LiveStatCard(
            value = "$scanCount",
            label = "Items Scanned",
            icon = "📱",
            modifier = Modifier.weight(1f)
        )
        LiveStatCard(
            value = String.format("%.1f", totalCO2Saved),
            label = "kg CO₂ Saved",
            icon = "🌍",
            modifier = Modifier.weight(1f)
        )
        LiveStatCard(
            value = if (scanCount > 0) "$averageEcoScore" else "-",
            label = "Eco Score",
            icon = "⭐",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun LiveStatCard(value: String, label: String, icon: String, modifier: Modifier) {
    Card(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DarkTheme.GreenPrimary.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = icon,
                fontSize = 28.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkTheme.GreenLight
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = DarkTheme.TextSecondary,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun QuickActionsSection(
    onScanClicked: () -> Unit,
    onHistoryClicked: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Scan Button
        Card(
            modifier = Modifier
                .weight(1.5f)
                .height(110.dp)
                .clickable(onClick = onScanClicked),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkTheme.GreenPrimary),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Scan Now",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        "Analyze item",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // History Button
        Card(
            modifier = Modifier
                .weight(1f)
                .height(110.dp)
                .clickable(onClick = onHistoryClicked),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            border = BorderStroke(1.dp, DarkTheme.AccentGreen.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.History,
                    contentDescription = null,
                    tint = DarkTheme.GreenLight,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "History",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTheme.TextPrimary
                )
            }
        }
    }
}

@Composable
fun EcoScoreProgressCard(
    scanCount: Int,
    averageEcoScore: Int,
    totalCO2Saved: Double
) {
    val progress = if (scanCount > 0) averageEcoScore / 10f else 0f
    val goalProgress = (scanCount.coerceAtMost(20) / 20f * 100).roundToInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DarkTheme.GreenPrimary.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Your Eco Impact",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkTheme.TextPrimary
                    )
                    Text(
                        if (scanCount > 0) "Keep it up! 🎉" else "Start scanning! 🌱",
                        fontSize = 12.sp,
                        color = DarkTheme.TextSecondary
                    )
                }
                Text(
                    if (scanCount > 0) "$averageEcoScore/10" else "-/10",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkTheme.GreenLight
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(DarkTheme.Background)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(DarkTheme.GreenPrimary, DarkTheme.GreenLight)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "🌱 ${String.format("%.1f", totalCO2Saved)} kg CO₂ saved",
                    fontSize = 12.sp,
                    color = DarkTheme.TextSecondary
                )
                Text(
                    "🎯 $goalProgress% to goal",
                    fontSize = 12.sp,
                    color = DarkTheme.GreenLight,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun DailyTipCard(tip: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkTheme.GreenPrimary.copy(alpha = 0.2f)
        ),
        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(DarkTheme.GreenPrimary)
            ) {
                Text("💡", fontSize = 26.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Daily Eco Tip",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTheme.GreenLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tip,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
fun RecentScansCard(
    recentScans: List<ScanHistory>,
    onScanClicked: () -> Unit,
    onViewAllClicked: () -> Unit,
    onScanItemClicked: (ScanHistory) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, DarkTheme.AccentGreen.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Recent Scans",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTheme.TextPrimary
                )
                if (recentScans.isNotEmpty()) {
                    TextButton(onClick = onViewAllClicked) {
                        Text(
                            "View All",
                            color = DarkTheme.GreenLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (recentScans.isEmpty()) {
                // Empty State
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📦", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No scans yet",
                        fontSize = 14.sp,
                        color = DarkTheme.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Start by scanning an item",
                        fontSize = 12.sp,
                        color = DarkTheme.TextSecondary.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onScanClicked,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkTheme.GreenPrimary
                        )
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scan First Item", fontSize = 14.sp)
                    }
                }
            } else {
                // Show Recent Scans
                recentScans.forEach { scan ->
                    RecentScanItem(
                        scan = scan,
                        onClick = { onScanItemClicked(scan) }
                    )
                    if (scan != recentScans.last()) {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun RecentScanItem(
    scan: ScanHistory,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkTheme.Background.copy(alpha = 0.6f)
        ),
        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DarkTheme.GreenPrimary.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Emoji
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkTheme.GreenPrimary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getCategoryEmoji(scan.wasteCategory),
                    fontSize = 22.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scan.itemName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTheme.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "♻️ ${scan.material}",
                        fontSize = 11.sp,
                        color = DarkTheme.TextSecondary,
                        maxLines = 1
                    )
                    Text(
                        text = "📅 ${formatDate(scan.timestamp)}",
                        fontSize = 11.sp,
                        color = DarkTheme.TextSecondary,
                        maxLines = 1
                    )
                }
            }

            // Eco Score Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(getEcoScoreColor(scan.ecoScore)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${scan.ecoScore}/10",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

// Helper functions
fun getCategoryEmoji(category: String): String {
    val lower = category.lowercase()
    return when {
        "electronic" in lower || "e-waste" in lower -> "🔌"
        "plastic" in lower -> "🧴"
        "paper" in lower -> "📄"
        "glass" in lower -> "🍾"
        "metal" in lower -> "🥫"
        "organic" in lower || "food" in lower -> "🍃"
        "textile" in lower || "cloth" in lower -> "👕"
        else -> "♻️"
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun getEcoScoreColor(score: Int): Color {
    return when {
        score >= 8 -> Color(0xFF4CAF50)
        score >= 6 -> Color(0xFF7CB342)
        score >= 4 -> Color(0xFFFFA726)
        else -> Color(0xFFEF5350)
    }
}