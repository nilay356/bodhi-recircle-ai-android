package com.example.myapplication.ui.screens.result

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myapplication.data.remote.model.ScanResult
import android.content.Intent
import androidx.compose.ui.platform.LocalContext

// Dark Theme Colors
object DarkTheme {
    val Background = Color(0xFF0F0F0F)
    val CardBackground = Color(0xFF1A1A1A)
    val GreenPrimary = Color(0xFF1B5E20)
    val GreenLight = Color(0xFF4CAF50)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0B0B0)
    val AccentGreen = Color(0xFF66BB6A)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    navController: NavHostController,
    result: ScanResult
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Eco Analysis",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 22.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DarkTheme.GreenPrimary
                ),
                modifier = Modifier.height(70.dp)
            )
        },
        containerColor = DarkTheme.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .background(DarkTheme.Background)
        ) {
            // Header Card with Gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(DarkTheme.GreenPrimary, DarkTheme.GreenLight)
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = result.itemName.uppercase(),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 2
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(top = 12.dp)
                    ) {
                        Text(
                            text = result.wasteCategory,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {

                // Eco Score Card
                EcoScoreCardDark(result.ecoScore)

                Spacer(modifier = Modifier.height(20.dp))

                // Material Composition Card
                if (result.materialComposition.isNotEmpty()) {
                    MaterialCompositionCard(result.materialComposition)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Quick Info Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InfoCardDark(
                        "Material",
                        result.material,
                        "♻️",
                        Modifier.weight(1f)
                    )
                    InfoCardDark(
                        "Decomposition",
                        result.decompositionTime,
                        "⏰",
                        Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Detailed Sections
                DetailSectionDark(
                    "🌍 Environmental Impact",
                    result.environmentalImpact,
                    Color(0xFF1B5E20).copy(alpha = 0.3f)
                )

                DetailSectionDark(
                    "♻️ How to Recycle",
                    result.recyclingInstructions,
                    Color(0xFF558B2F).copy(alpha = 0.3f)
                )

                DetailSectionDark(
                    "🔄 Reuse Ideas",
                    result.reuseIdeas,
                    Color(0xFF00897B).copy(alpha = 0.3f)
                )

                DetailSectionDark(
                    "💨 Carbon Savings",
                    result.carbonSavings,
                    Color(0xFF6A4C93).copy(alpha = 0.3f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Share Button
                Button(
                    onClick = {
                        val shareText = buildString {
                            appendLine("🌱 Eco Waste Scanner Results")
                            appendLine("━━━━━━━━━━━━━━━━━━━")
                            appendLine("📦 Item: ${result.itemName}")
                            appendLine("♻️ Material: ${result.material}")
                            appendLine("📂 Category: ${result.wasteCategory}")
                            appendLine("⭐ Eco Score: ${result.ecoScore}/10")
                            appendLine()
                            appendLine("🌍 Environmental Impact:")
                            appendLine(result.environmentalImpact)
                            appendLine()
                            appendLine("♻️ How to Recycle:")
                            appendLine(result.recyclingInstructions)
                            appendLine()
                            appendLine("🔄 Reuse Ideas:")
                            appendLine(result.reuseIdeas)
                            appendLine()
                            appendLine("💨 Carbon Savings:")
                            appendLine(result.carbonSavings)
                            appendLine()
                            appendLine("⏰ Decomposition: ${result.decompositionTime}")
                            appendLine()
                            appendLine("Scanned with Eco Waste Scanner 🌿")
                        }

                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Eco Analysis: ${result.itemName}")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Results"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkTheme.AccentGreen
                    )
                ) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SHARE RESULTS", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

// Scan Another Button
                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkTheme.GreenPrimary
                    )
                ) {
                    Icon(
                        Icons.Filled.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SCAN ANOTHER ITEM", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun EcoScoreCardDark(score: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(getScoreColorDark(score).copy(alpha = 0.15f))
                    .border(2.dp, getScoreColorDark(score), RoundedCornerShape(24.dp))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "$score",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = getScoreColorDark(score)
                    )
                    Text(
                        "/10",
                        fontSize = 12.sp,
                        color = getScoreColorDark(score),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 20.dp)
            ) {
                Text(
                    "Eco Score",
                    fontSize = 14.sp,
                    color = DarkTheme.TextSecondary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = getScoreDescriptionDark(score),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTheme.TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = getScoreEmojiDark(score),
                    fontSize = 36.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun MaterialCompositionCard(composition: Map<String, Int>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, DarkTheme.AccentGreen.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Material Composition",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = DarkTheme.TextPrimary,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            composition.forEach { (material, percentage) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = material,
                        color = DarkTheme.TextSecondary,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "$percentage%",
                        color = DarkTheme.GreenLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(50.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                    )
                }

                // Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(DarkTheme.CardBackground.copy(alpha = 0.5f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(percentage / 100f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(DarkTheme.GreenLight)
                    )
                }

                if (composition.keys.last() != material) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun InfoCardDark(label: String, value: String, icon: String, modifier: Modifier) {
    Card(
        modifier = modifier.height(120.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        border = BorderStroke(1.dp, DarkTheme.AccentGreen.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = icon,
                fontSize = 32.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                label,
                fontSize = 12.sp,
                color = DarkTheme.TextSecondary,
                fontWeight = FontWeight.Medium
            )
            Text(
                value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTheme.AccentGreen,
                modifier = Modifier.padding(top = 4.dp),
                maxLines = 2,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun DetailSectionDark(title: String, content: String, borderColor: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = DarkTheme.GreenLight,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            Text(
                content,
                fontSize = 14.sp,
                color = DarkTheme.TextSecondary,
                lineHeight = 22.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}

private fun getScoreColorDark(score: Int) = when {
    score >= 8 -> Color(0xFF66BB6A)
    score >= 6 -> Color(0xFF81C784)
    score >= 4 -> Color(0xFFFFA726)
    else -> Color(0xFFEF5350)
}

private fun getScoreDescriptionDark(score: Int) = when {
    score >= 8 -> "Excellent!"
    score >= 6 -> "Good Option"
    score >= 4 -> "Fair Impact"
    else -> "Poor Impact"
}

private fun getScoreEmojiDark(score: Int) = when {
    score >= 8 -> "🌱"
    score >= 6 -> "♻️"
    score >= 4 -> "⚠️"
    else -> "❌"
}