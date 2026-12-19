package com.example.myapplication.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.myapplication.ui.screens.result.DarkTheme
import com.example.myapplication.utils.OnboardingPrefs

@Composable
fun SettingsScreen(navController: NavHostController) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val scanCount by viewModel.scanCount.collectAsState(initial = 0)
    val context = LocalContext.current

    var showClearDataDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkTheme.Background)
    ) {
        // Green gradient header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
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
            SettingsHeader()

            // Profile Card
            ProfileCard(scanCount = scanCount)

            Spacer(modifier = Modifier.height(20.dp))

            // Settings Sections
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // General Section
                SettingsSectionTitle("General")

                SettingsItem(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    subtitle = "Eco tips and reminders",
                    hasToggle = true
                )

                SettingsItem(
                    icon = Icons.Default.Language,
                    title = "Language",
                    subtitle = "English",
                    onClick = { }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Data Section
                SettingsSectionTitle("Data & Storage")
                SettingsItem(
                    icon = Icons.Default.Refresh,
                    title = "Reset Onboarding",
                    subtitle = "Show onboarding screens again",
                    onClick = {
                        OnboardingPrefs.resetOnboarding(context)
                        navController.navigate("onboarding") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    iconColor = Color(0xFF2196F3)
                )

                SettingsItem(
                    icon = Icons.Default.DeleteSweep,
                    title = "Clear Scan History",
                    subtitle = "$scanCount scans stored",
                    onClick = { showClearDataDialog = true },
                    iconColor = Color(0xFFEF5350)
                )

                SettingsItem(
                    icon = Icons.Default.Storage,
                    title = "Clear Chat History",
                    subtitle = "Remove all chat messages",
                    onClick = { },
                    iconColor = Color(0xFFFFA726)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // About Section
                SettingsSectionTitle("About")

                SettingsItem(
                    icon = Icons.Default.Info,
                    title = "About App",
                    subtitle = "Version 1.0.0",
                    onClick = { showAboutDialog = true }
                )

                SettingsItem(
                    icon = Icons.Default.Star,
                    title = "Rate App",
                    subtitle = "Love this app? Rate us!",
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store"))
                        context.startActivity(intent)
                    }
                )

                SettingsItem(
                    icon = Icons.Default.Share,
                    title = "Share App",
                    subtitle = "Invite friends to go green",
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Check out this amazing Eco Waste Scanner app! 🌱♻️")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                    }
                )

                SettingsItem(
                    icon = Icons.Default.Email,
                    title = "Contact Us",
                    subtitle = "Report bugs or suggest features",
                    onClick = {
                        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:support@ecowasteapp.com")
                            putExtra(Intent.EXTRA_SUBJECT, "Eco Waste Scanner Feedback")
                        }
                        context.startActivity(emailIntent)
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Footer
                Text(
                    text = "Made with 💚 for a greener planet",
                    fontSize = 13.sp,
                    color = DarkTheme.TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Version 1.0.0",
                    fontSize = 11.sp,
                    color = DarkTheme.TextSecondary.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Clear Data Dialog
    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text("Clear All Data?", fontWeight = FontWeight.Bold) },
            text = { Text("This will delete all $scanCount scans from your history. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllData()
                        showClearDataDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete All", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text("Cancel", color = DarkTheme.GreenLight)
                }
            },
            containerColor = DarkTheme.CardBackground,
            textContentColor = DarkTheme.TextPrimary,
            titleContentColor = DarkTheme.TextPrimary,
            shape = RoundedCornerShape(22.dp)
        )
    }

    // About Dialog
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("🌱", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Eco Waste Scanner", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "An AI-powered waste analysis app that helps you make eco-friendly choices.",
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Version 1.0.0", fontSize = 12.sp, color = DarkTheme.TextSecondary)
                    Text("Powered by NVIDIA AI", fontSize = 12.sp, color = DarkTheme.TextSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = DarkTheme.GreenLight)
                }
            },
            containerColor = DarkTheme.CardBackground,
            textContentColor = DarkTheme.TextPrimary,
            titleContentColor = DarkTheme.TextPrimary,
            shape = RoundedCornerShape(22.dp)
        )
    }
}

@Composable
fun SettingsHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                text = "Settings",
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontSize = 30.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Customize your eco experience",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun ProfileCard(scanCount: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        border = BorderStroke(1.5.dp, DarkTheme.GreenLight.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            DarkTheme.GreenPrimary.copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(DarkTheme.GreenPrimary.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🌿", fontSize = 32.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Eco Warrior",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkTheme.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$scanCount items scanned",
                    fontSize = 13.sp,
                    color = DarkTheme.TextSecondary
                )
            }

            Surface(
                color = DarkTheme.GreenPrimary.copy(alpha = 0.25f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.3f))
            ) {
                Text(
                    text = if (scanCount >= 20) "🏆 Pro" else if (scanCount >= 10) "⭐ Expert" else "🌱 Beginner",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTheme.GreenLight,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = DarkTheme.GreenLight,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    hasToggle: Boolean = false,
    iconColor: Color = DarkTheme.GreenLight
) {
    var isToggled by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick)
                else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.CardBackground),
        border = BorderStroke(1.dp, DarkTheme.GreenLight.copy(alpha = 0.15f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTheme.TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = DarkTheme.TextSecondary
                )
            }

            if (hasToggle) {
                Switch(
                    checked = isToggled,
                    onCheckedChange = { isToggled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DarkTheme.GreenLight,
                        checkedTrackColor = DarkTheme.GreenPrimary.copy(alpha = 0.5f),
                        uncheckedThumbColor = DarkTheme.TextSecondary,
                        uncheckedTrackColor = DarkTheme.Background
                    )
                )
            } else if (onClick != null) {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = DarkTheme.TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}