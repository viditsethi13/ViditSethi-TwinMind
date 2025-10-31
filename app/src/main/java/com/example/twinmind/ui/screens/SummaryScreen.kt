package com.example.twinmind.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.twinmind.ui.viewmodels.SummaryViewModel
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun SummaryScreen(sessionId: String, vm: SummaryViewModel = hiltViewModel()) {
    val summary by vm.summaryFlow(sessionId).collectAsState(initial = null)
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (summary == null) {
            Text("No summary yet")
            return@Column
        }
        when (summary!!.status) {
            "GENERATING" -> {
                Row {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generating summary...")
                }
            }
            "DONE" -> {
                Text("Title")
                Text(summary!!.title ?: "")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Summary")
                Text(summary!!.summary ?: "")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Action Items")
                Text(summary!!.actionItems ?: "")
                Spacer(modifier = Modifier.height(8.dp))
                Text("Key Points")
                Text(summary!!.keyPoints ?: "")
            }
            "ERROR" -> {
                Text("Error generating summary")
                Button(onClick = {
                    vm.retrySummaryGeneration(sessionId)
                }) {
                    Text("Retry")
                }
            }
            else -> {
                Text("Status: ${summary!!.status}")
            }
        }
    }
}