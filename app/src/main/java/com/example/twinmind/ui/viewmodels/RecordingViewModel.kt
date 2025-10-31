package com.example.twinmind.ui.viewmodels

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.twinmind.recording.RecordingService
import com.example.twinmind.data.AppDatabase
import com.example.twinmind.data.RecordingRepository
import com.example.twinmind.data.SessionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class RecordingViewModel @Inject constructor(
    application: Application,
    private val db: AppDatabase,
    private val repo: RecordingRepository
) : AndroidViewModel(application) {

    private val _sessions = repo.getAllSessions() // Use the injected repository
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    val sessions: StateFlow<List<SessionEntity>> = _sessions
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused

    private val _navigationEvents = MutableSharedFlow<String>()
    val navigationEvents = _navigationEvents.asSharedFlow()

    private val _elapsedTime = MutableStateFlow(0L) // Time in seconds
    val elapsedTime: StateFlow<Long> = _elapsedTime

    private var timerJob: Job? = null

    private fun startTimer() {
        timerJob?.cancel() // Cancel any existing timer
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _elapsedTime.value++
            }
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
    }

    private fun stopTimer() {
        timerJob?.cancel()
        _elapsedTime.value = 0L // Reset timer
    }

    fun startRecording(context: Context, sessionId: String) {
        _isRecording.value = true
        _isPaused.value = false
        startTimer()
        val intent = Intent(context, RecordingService::class.java).apply {
            action = RecordingService.ACTION_START
            putExtra(RecordingService.EXTRA_SESSION_ID, sessionId)
        }
        context.startService(intent)
    }

    fun pauseRecording(context: Context, sessionId: String) {
        _isPaused.value = true
        pauseTimer()
        val intent = Intent(context, RecordingService::class.java).apply {
            action = RecordingService.ACTION_PAUSE
            putExtra(RecordingService.EXTRA_SESSION_ID, sessionId)
        }
        context.startService(intent)
    }

    fun resumeRecording(context: Context, sessionId: String) {
        _isPaused.value = false
        startTimer()
        val intent = Intent(context, RecordingService::class.java).apply {
            action = RecordingService.ACTION_RESUME
            putExtra(RecordingService.EXTRA_SESSION_ID, sessionId)
        }
        context.startService(intent)
    }

    fun stopRecording(context: Context, sessionId: String) {
        _isRecording.value = false
        _isPaused.value = false
        stopTimer()
        val intent = Intent(context, RecordingService::class.java).apply {
            action = RecordingService.ACTION_STOP
            putExtra(RecordingService.EXTRA_SESSION_ID, sessionId)
        }
        context.startService(intent)
        viewModelScope.launch {
            _navigationEvents.emit(sessionId)
        }
    }

    fun createNewSessionAndReturnId(): String {
        val id = UUID.randomUUID().toString()
        viewModelScope.launch {
            repo.addSession(id)
        }
        return id
    }

    fun getTranscript(sessionId: String) = kotlinx.coroutines.flow.flow {
        emit(repo.getTranscriptForSession(sessionId))
    }

    fun onViewSummary(sessionId: String) {
        viewModelScope.launch {
            _navigationEvents.emit("summary/$sessionId")
        }
    }
}
