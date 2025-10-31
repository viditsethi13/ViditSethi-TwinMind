package com.example.twinmind.ui.nav

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.twinmind.ui.screens.DashboardScreen
import com.example.twinmind.ui.screens.RecordingScreen
import com.example.twinmind.ui.screens.SummaryScreen
import com.example.twinmind.ui.screens.TranscriptScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(onOpenRecording = { sessionId ->
                navController.navigate("recording/$sessionId")
            })
        }

        composable("recording/{sessionId}") { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
            // RecordingScreen does not take this lambda. Remove it.
            RecordingScreen(sessionId = sessionId, navController = navController)
        }

        composable("transcript/{sessionId}") { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
            TranscriptScreen(sessionId, navController = navController)
        }

        composable("summary/{sessionId}") { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: return@composable
            // Assuming you have a SummaryScreen composable
            SummaryScreen(sessionId = sessionId)
        }
    }

}