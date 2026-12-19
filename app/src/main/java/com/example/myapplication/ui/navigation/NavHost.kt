package com.example.myapplication.ui.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.myapplication.data.remote.model.ScanResult
import com.example.myapplication.ui.screens.aiChat.ChatScreen
import com.example.myapplication.ui.screens.analytics.AnalyticsScreen
import com.example.myapplication.ui.screens.history.HistoryScreen
import com.example.myapplication.ui.screens.home.HomeScreen
import com.example.myapplication.ui.screens.onboarding.OnboardingScreen
import com.example.myapplication.ui.screens.result.ResultScreen
import com.example.myapplication.ui.screens.scanner.ScannerScreen
import com.example.myapplication.ui.screens.settings.SettingsScreen
import com.example.myapplication.ui.screens.splash.SplashScreen
import com.example.myapplication.utils.OnboardingPrefs
import com.google.gson.Gson
import java.net.URLDecoder

@Composable
fun ReCircleNavHost(
    modifier: Modifier = Modifier,
    startDestination: String = "splash",
    navController: NavHostController
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable("splash") {
            SplashScreen(
                onSplashFinished = {
                    val isOnboardingDone = OnboardingPrefs.isOnboardingCompleted(context)
                    if (isOnboardingDone) {
                        navController.navigate("home") {
                            popUpTo("splash") { inclusive = true }
                        }
                    } else {
                        navController.navigate("onboarding") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("onboarding") {
            OnboardingScreen(
                onFinished = {
                    OnboardingPrefs.setOnboardingCompleted(context)
                    navController.navigate("home") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(navController)
        }

        composable("scanner") {
            ScannerScreen(navController)
        }

        composable("result/{resultJson}") { backStackEntry ->
            val resultJson = backStackEntry.arguments?.getString("resultJson")

            val result = if (!resultJson.isNullOrEmpty()) {
                try {
                    val decodedJson = URLDecoder.decode(resultJson, "UTF-8")
                    Gson().fromJson(decodedJson, ScanResult::class.java)
                } catch (e: Exception) {
                    Log.e("RESULT_SCREEN", "Failed to parse result: ${e.message}", e)
                    null
                }
            } else {
                null
            }

            if (result != null) {
                ResultScreen(navController = navController, result = result)
            }
        }

        composable("history") {
            HistoryScreen(navController)
        }

        composable("analytics") {
            AnalyticsScreen(navController)
        }

        composable("ai-chat") {
            ChatScreen(navController)
        }

        composable("settings") {
            SettingsScreen(navController)
        }
    }
}