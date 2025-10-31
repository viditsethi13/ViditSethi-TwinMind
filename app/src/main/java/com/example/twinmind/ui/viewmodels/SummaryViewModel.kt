package com.example.twinmind.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.twinmind.data.SummaryRepository
import com.example.twinmind.work.SummaryGenerationWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val repository: SummaryRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    fun summaryFlow(sessionId: String) = repository.getSummaryFlow(sessionId)

    fun retrySummaryGeneration(sessionId: String) {
        // Create the input data for the worker
        val inputData = workDataOf(SummaryGenerationWorker.KEY_SESSION_ID to sessionId)

        // Create a new one-time work request
        // ...and here.
        val summaryWorkRequest = OneTimeWorkRequestBuilder<SummaryGenerationWorker>()
            .setInputData(inputData)
            .build()

        // Enqueue the work with a unique name to avoid duplicates if one is already running
        WorkManager.getInstance(context).enqueueUniqueWork(
            "summary_$sessionId",
            ExistingWorkPolicy.REPLACE, // REPLACE will cancel and restart if it's already running
            summaryWorkRequest
        )
    }
}