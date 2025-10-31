package com.example.twinmind.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.twinmind.ui.viewmodels.RecordingViewModel

@Composable
fun TranscriptScreen(sessionId: String, vm: RecordingViewModel = hiltViewModel(), navController: NavController) {
    var transcript by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        vm.getTranscript(sessionId).collect {
                transcriptEntity -> transcript+= transcriptEntity.toString()
        }
        vm.navigationEvents.collect { route ->
            navController.navigate(route)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {

        if (transcript != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    if (transcript.isNotEmpty()) {
                        Text(transcript)
                    } else {
                        Text("Transcript is generating...")
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // --- 4. Add the "View Summary" button ---
                    Button(
                        onClick = { vm.onViewSummary(sessionId) },
                    ) {
                        Text("View Summary")
                    }
                }
            }
        } else {
            CircularProgressIndicator()
        }
    }
}
