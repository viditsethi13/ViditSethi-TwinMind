package com.example.twinmind.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.twinmind.ui.viewmodels.RecordingViewModel

@Composable
fun RecordingScreen(
    sessionId: String,
    navController: NavController,
    vm: RecordingViewModel = hiltViewModel()
) {


    LaunchedEffect(Unit) {
        vm.navigationEvents.collect { receivedSessionId ->
            // Navigate to the transcript screen when an event is received
            navController.navigate("transcript/$receivedSessionId") {
                // Optional: Clear the recording screen from the back stack
                popUpTo("recording/$sessionId") {
                    inclusive = true
                }
            }
        }
    }
    // Get the current context to pass to ViewModel functions that interact with the Service
    val context = LocalContext.current

    // Collect state from the ViewModel to drive the UI
    val isRecording by vm.isRecording.collectAsState()
    val isPaused by vm.isPaused.collectAsState()
    val elapsedTime by vm.elapsedTime.collectAsState()

    // Determine the current state text to display to the user
    val statusText = when {
        isRecording && !isPaused -> "Recording..."
        isPaused -> "Paused"
        else -> "Ready to Record"
    }

    // Format the elapsed time into MM:SS format
    val minutes = elapsedTime / 60
    val seconds = elapsedTime % 60
    val timerText = String.format("%02d:%02d", minutes, seconds)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Display the current status
        Text(
            text = statusText,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )

        // --- 2. Add Timer Display ---
        // Display the timer only when recording has started
        if (isRecording) {
            Text(
                text = timerText,
                fontSize = 48.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.height(60.dp) // Give it space
            )
        } else {
            // Placeholder to prevent UI from jumping
            Spacer(modifier = Modifier.height(60.dp))
        }
        // -------------------------

        Spacer(modifier = Modifier.height(16.dp))

        // Main action button for Record/Pause/Resume
        Button(
            onClick = {
                when {
                    // If not recording, start a new recording session
                    !isRecording -> vm.startRecording(context, sessionId)
                    // If recording but paused, resume it
                    isPaused -> vm.resumeRecording(context, sessionId)
                    // If recording and active, pause it
                    else -> vm.pauseRecording(context, sessionId)
                }
            },
            // Dynamic button colors based on the state
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRecording && !isPaused) Color.Red else Color.DarkGray
            ),
            modifier = Modifier.size(120.dp) // Large, circular button
        ) {
            // Dynamic icon based on the state
            val icon = when {
                !isRecording -> Icons.Default.FiberManualRecord
                //play
                isPaused -> Icons.Default.PlayArrow
                //pause
                else -> Icons.Default.Pause
            }
            Icon(
                imageVector = icon,
                contentDescription = statusText,
                modifier = Modifier.size(60.dp),
                tint = Color.White
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Row for the Stop button, only visible if recording has started
        if (isRecording) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { vm.stopRecording(context, sessionId) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                ) {
                    Text("Stop", color = Color.White)
                }
            }
        }
    }
}
