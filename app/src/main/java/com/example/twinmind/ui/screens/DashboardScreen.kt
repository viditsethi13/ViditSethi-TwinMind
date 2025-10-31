package com.example.twinmind.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.twinmind.ui.viewmodels.RecordingViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text

@Composable
fun DashboardScreen(
    onOpenRecording: (String) -> Unit,
    vm: RecordingViewModel = hiltViewModel()
) {
    val sessions by vm.sessions.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = {
            val sessionId = vm.createNewSessionAndReturnId()
            onOpenRecording(sessionId)
        }) {
            Text("Start Recording")
        }

        Spacer(Modifier.height(16.dp))
        Text("Sessions")

        LazyColumn {
            items(sessions) { s ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clickable { onOpenRecording(s.sessionId) }
                ) {
                    Column {
                        Text("Session: ${s.sessionId}")
                        Text("Status: ${s.status}")
                    }
                }
            }
        }
    }
}
