package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.navigation.ReCircleNavHost
import com.example.myapplication.ui.theme.MyApplicationTheme
import androidx.compose.ui.Modifier
import com.example.myapplication.ui.components.ReCircleBottomNavBar
import com.example.myapplication.ui.screens.result.DarkTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute != null
            && !currentRoute.startsWith("result")
            && currentRoute != "splash"
            && currentRoute != "onboarding"

    // Check if current screen needs keyboard handling
    val isKeyboardScreen = currentRoute == "ai-chat"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkTheme.Background)
            .navigationBarsPadding()
            .then(
                if (isKeyboardScreen) {
                    Modifier.windowInsetsPadding(WindowInsets.ime)
                } else {
                    Modifier
                }
            )
    ) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    ReCircleBottomNavBar(
                        navController = navController
                    )
                }
            },
            containerColor = DarkTheme.Background
        ) { innerPadding ->
            ReCircleNavHost(
                navController = navController,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(DarkTheme.Background)
            )
        }
    }
}