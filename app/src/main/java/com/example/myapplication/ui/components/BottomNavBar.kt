package com.example.myapplication.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.myapplication.ui.screens.result.DarkTheme
import androidx.compose.foundation.clickable

/**
 * Floating Bottom Navigation Bar with center scan button
 */
@Composable
fun ReCircleBottomNavBar(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    // Hide on result screen
    if (currentRoute?.startsWith("result") == true) {
        return
    }

    val menuItems = listOf(
        BottomNavItem("home", "Home", Icons.Default.Home, false),
        BottomNavItem("analytics", "Stats", Icons.Default.BarChart, false),
        BottomNavItem("scanner", "Scan", Icons.Default.CameraAlt, false), // Center item
        BottomNavItem("ai-chat", "Chat", Icons.Default.Chat, false),
        BottomNavItem("settings", "Settings", Icons.Default.Settings, false)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Background card (without center space)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(DarkTheme.CardBackground)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = Color.Black.copy(alpha = 0.3f),
                    spotColor = Color.Black.copy(alpha = 0.5f)
                )
                .selectableGroup()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left items (home, history)
            repeat(2) { index ->
                val item = menuItems[index]
                val selected = currentRoute == item.route

                BottomNavItemDark(
                    item = item,
                    selected = selected,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            // Spacer for center button
            Spacer(modifier = Modifier.width(80.dp))

            // Right items (chat, settings)
            repeat(2) { index ->
                val item = menuItems[index + 3]
                val selected = currentRoute == item.route

                BottomNavItemDark(
                    item = item,
                    selected = selected,
                    onClick = {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }

        // Center Scan Button (Floating)
        val scanItem = menuItems[2]
        val scanSelected = currentRoute == scanItem.route

        FloatingActionButton(
            onClick = {
                navController.navigate(scanItem.route) {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            modifier = Modifier
                .size(74.dp)
                .align(Alignment.TopCenter)
                .shadow(
                    elevation = if (scanSelected) 25.dp else 20.dp,
                    shape = CircleShape,
                    ambientColor = DarkTheme.GreenPrimary,
                    spotColor = DarkTheme.GreenLight
                ),
            shape = CircleShape,
            containerColor = DarkTheme.GreenPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = if (scanSelected) 25.dp else 20.dp,
                pressedElevation = 30.dp
            ),
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Scan",
                modifier = Modifier.size(32.dp),
                tint = Color.White
            )
        }

        // Scan label
        Text(
            text = "Scan",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (scanSelected) DarkTheme.GreenLight else DarkTheme.TextSecondary,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
        )
    }
}

@Composable
fun RowScope.BottomNavItemDark(
    item: BottomNavItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected)
            DarkTheme.GreenPrimary.copy(alpha = 0.15f)
        else
            Color.Transparent
    )

    val iconColor by animateColorAsState(
        targetValue = if (selected)
            DarkTheme.GreenLight
        else
            DarkTheme.TextSecondary
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .height(70.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.label,
                tint = iconColor,
                modifier = Modifier.size(
                    if (selected) 24.dp else 20.dp
                )
            )

            if (selected) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = iconColor,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Data class for bottom navigation items
 */
data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selected: Boolean
)