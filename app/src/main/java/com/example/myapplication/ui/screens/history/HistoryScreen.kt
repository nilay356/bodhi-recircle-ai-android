package com.example.myapplication.ui.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun HistoryScreen(navController: NavHostController) {
    val viewModel: HistoryViewModel = hiltViewModel()
    val searchResults by viewModel.searchResults.collectAsState(initial = emptyList())
    val favoriteScans by viewModel.favoriteScans.collectAsState(initial = emptyList())
    val scanCount by viewModel.scanCount.collectAsState(initial = 0)
    val showFavoritesOnly = viewModel.showFavoritesOnly.value

    val displayScans = if (showFavoritesOnly) favoriteScans else searchResults

    var searchQuery by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val averageEcoScore = remember(displayScans) {
        if (displayScans.isEmpty()) 0
        else displayScans.map { it.ecoScore }.average().roundToInt()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkTheme.Background)
    ) {
        // Green gradient header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkTheme.GreenPrimary,
                            DarkTheme.GreenLight.copy(alpha = 0.55f),
                            DarkTheme.Background.copy(alpha = 0.92f),
                            DarkTheme.Background
                        )
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            HistoryTopHeader(
                scansAvailable = displayScans.isNotEmpty(),
                onClearClicked = { showDeleteDialog = true }
            )

            // Search Bar
            SearchBar(
                query = searchQuery,
                onQueryChanged = {
                    searchQuery = it
                    viewModel.updateSearchQuery(it)
                },
                showFavoritesOnly = showFavoritesOnly,
                onToggleFavorites = {
                    viewModel.showFavoritesOnly.value = !showFavoritesOnly
                },
                favoriteCount = favoriteScans.size
            )

            if (displayScans.isEmpty()) {
                EmptyHistoryState(
                    onScanClicked = { navController.navigate("scanner") },
                    isFavoritesMode = showFavoritesOnly,
                    isSearchMode = searchQuery.isNotBlank()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp, end = 16.dp,
                        top = 12.dp, bottom = 120.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        HistoryStatsCard(
                            scanCount = displayScans.size,
                            averageEcoScore = averageEcoScore
                        )
                    }

                    item {
                        Text(
                            text = if (showFavoritesOnly) "Favorite Scans" else "Recent Scans",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }

                    items(displayScans) { scan ->
                        HistoryItemCard(
                            scan = scan,
                            onDelete = { viewModel.deleteScan(scan) },
                            onFavoriteToggle = { viewModel.toggleFavorite(scan) },
                            onClick = {
                                val result = ScanResult(
                                    itemName = scan.itemName,
                                    material = scan.material,
                                    wasteCategory = scan.wasteCategory,
                                    environmentalImpact = scan.environmentalImpact,
                                    decompositionTime = scan.decompositionTime,
                                    recyclingInstructions = scan.recyclingInstructions,
                                    reuseIdeas = scan.reuseIdeas,
                                    carbonSavings = scan.carbonSavings,
                                    ecoScore = scan.ecoScore,
                                    materialComposition = parseMaterialComposition(scan.materialComposition)
                                )
                                val resultJson = Gson().toJson(result)
                                val encodedJson = java.net.URLEncoder.encode(resultJson, "UTF-8")
                                navController.navigate("result/$encodedJson")
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        ClearHistoryDialog(
            scanCount = scanCount,
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                viewModel.deleteAllScans()
                showDeleteDialog = false
            }
        )
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChanged: (String) -> Unit,
    showFavoritesOnly: Boolean,
    onToggleFavorites: () -> Unit,
    favoriteCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Search Field
        Card(
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
            border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = DarkTheme.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                TextField(
                    value = query,
                    onValueChange = onQueryChanged,
                    placeholder = {
                        Text(
                            "Search scans...",
                            color = DarkTheme.TextSecondary.copy(alpha = 0.6f),
                            fontSize = 14.sp
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = DarkTheme.TextPrimary,
                        unfocusedTextColor = DarkTheme.TextPrimary,
                        cursorColor = DarkTheme.GreenLight
                    ),
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
                )
            }
        }

        // Favorites Filter Button
        IconButton(
            onClick = onToggleFavorites,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (showFavoritesOnly)
                        DarkTheme.GreenPrimary.copy(alpha = 0.3f)
                    else
                        DarkTheme.CardBackground
                )
        ) {
            BadgedBox(
                badge = {
                    if (favoriteCount > 0) {
                        Badge(
                            containerColor = DarkTheme.GreenLight,
                            contentColor = Color.Black
                        ) {
                            Text(
                                "$favoriteCount",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            ) {
                Icon(
                    if (showFavoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorites",
                    tint = if (showFavoritesOnly) Color(0xFFEF5350) else DarkTheme.TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun HistoryTopHeader(
    scansAvailable: Boolean,
    onClearClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                text = "Scan History",
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontSize = 30.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Track your eco scans",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (scansAvailable) {
            IconButton(
                onClick = onClearClicked,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
            ) {
                Icon(
                    Icons.Default.DeleteSweep,
                    contentDescription = "Clear all",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyHistoryState(
    onScanClicked: () -> Unit,
    isFavoritesMode: Boolean,
    isSearchMode: Boolean
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground.copy(alpha = 0.94f)),
            border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.28f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = when {
                        isSearchMode -> "🔍"
                        isFavoritesMode -> "❤️"
                        else -> "📋"
                    },
                    fontSize = 76.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = when {
                        isSearchMode -> "No results found"
                        isFavoritesMode -> "No favorites yet"
                        else -> "No scans yet"
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkTheme.TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = when {
                        isSearchMode -> "Try a different search term"
                        isFavoritesMode -> "Tap the heart icon on any scan to add it to favorites"
                        else -> "Start scanning waste items to build your personal eco history."
                    },
                    fontSize = 14.sp,
                    color = DarkTheme.TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )

                if (!isSearchMode && !isFavoritesMode) {
                    Spacer(modifier = Modifier.height(26.dp))
                    Button(
                        onClick = onScanClicked,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkTheme.GreenPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Start Scanning", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryStatsCard(scanCount: Int, averageEcoScore: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground.copy(alpha = 0.92f)),
        border = BorderStroke(1.5.dp, DarkTheme.GreenLight.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DarkTheme.GreenPrimary.copy(alpha = 0.15f),
                            Color.Transparent,
                            DarkTheme.GreenLight.copy(alpha = 0.08f)
                        )
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HistoryStatBlock("📱", "$scanCount", "Total", Modifier.weight(1f))
            VerticalSoftDivider()
            HistoryStatBlock("⭐", "$averageEcoScore/10", "Avg Score", Modifier.weight(1f))
            VerticalSoftDivider()
            HistoryStatBlock("🌱", "Eco", "Warrior", Modifier.weight(1f))
        }
    }
}

@Composable
fun HistoryStatBlock(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = DarkTheme.GreenLight, maxLines = 1)
        Text(text = label, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = DarkTheme.TextSecondary, maxLines = 1)
    }
}

@Composable
fun VerticalSoftDivider() {
    Box(
        modifier = Modifier
            .height(40.dp)
            .width(1.dp)
            .background(DarkTheme.GreenLight.copy(alpha = 0.22f))
    )
}

@Composable
fun HistoryItemCard(
    scan: ScanHistory,
    onDelete: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onClick: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground.copy(alpha = 0.96f)),
        border = BorderStroke(
            1.dp,
            if (scan.isFavorite) Color(0xFFEF5350).copy(alpha = 0.3f)
            else DarkTheme.GreenLight.copy(alpha = 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            if (scan.isFavorite) Color(0xFFEF5350).copy(alpha = 0.05f)
                            else DarkTheme.GreenPrimary.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                DarkTheme.GreenLight.copy(alpha = 0.3f),
                                DarkTheme.GreenPrimary.copy(alpha = 0.22f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = getCategoryEmoji(scan.wasteCategory), fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scan.itemName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkTheme.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = DarkTheme.GreenPrimary.copy(alpha = 0.24f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = scan.wasteCategory,
                            fontSize = 10.sp,
                            color = DarkTheme.GreenLight,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .widthIn(max = 120.dp)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    EcoScorePill(score = scan.ecoScore)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "📅 ${formatDate(scan.timestamp)}", fontSize = 11.sp, color = DarkTheme.TextSecondary)
                    Text(text = "♻️ ${scan.material}", fontSize = 11.sp, color = DarkTheme.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            // Favorite and Delete Buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        if (scan.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (scan.isFavorite) Color(0xFFEF5350) else DarkTheme.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEF5350).copy(alpha = 0.1f))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF5350), modifier = Modifier.size(16.dp))
                }
            }
        }
    }

    if (showDeleteConfirm) {
        DeleteScanDialog(
            itemName = scan.itemName,
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                onDelete()
                showDeleteConfirm = false
            }
        )
    }
}

@Composable
fun EcoScorePill(score: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(getEcoScoreBackgroundColor(score)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$score/10", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
            color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ClearHistoryDialog(scanCount: Int, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear History?", fontWeight = FontWeight.Bold) },
        text = { Text("This will delete all $scanCount scans. This action cannot be undone.") },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)), shape = RoundedCornerShape(12.dp)) {
                Text("Delete All", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = DarkTheme.GreenLight) } },
        containerColor = DarkTheme.CardBackground,
        textContentColor = DarkTheme.TextPrimary,
        titleContentColor = DarkTheme.TextPrimary,
        shape = RoundedCornerShape(22.dp)
    )
}

@Composable
fun DeleteScanDialog(itemName: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Scan?", fontWeight = FontWeight.Bold) },
        text = { Text("Remove \"$itemName\" from history.") },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)), shape = RoundedCornerShape(12.dp)) {
                Text("Delete", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = DarkTheme.GreenLight) } },
        containerColor = DarkTheme.CardBackground,
        textContentColor = DarkTheme.TextPrimary,
        titleContentColor = DarkTheme.TextPrimary,
        shape = RoundedCornerShape(22.dp)
    )
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun getEcoScoreBackgroundColor(score: Int): Color = when {
    score >= 8 -> Color(0xFF4CAF50)
    score >= 6 -> Color(0xFF7CB342)
    score >= 4 -> Color(0xFFFFA726)
    else -> Color(0xFFEF5350)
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

fun parseMaterialComposition(json: String): Map<String, Int> {
    return try {
        if (json.isBlank()) emptyMap()
        else {
            val type = object : TypeToken<Map<String, Int>>() {}.type
            Gson().fromJson<Map<String, Int>>(json, type) ?: emptyMap()
        }
    } catch (e: Exception) { emptyMap() }
}