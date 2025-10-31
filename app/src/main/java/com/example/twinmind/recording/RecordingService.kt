package com.example.twinmind.recording

import AudioRecorder
import android.Manifest
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.IBinder
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import androidx.work.BackoffPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.twinmind.data.AppDatabase
import com.example.twinmind.data.ChunkEntity
import com.example.twinmind.data.SessionEntity
import com.example.twinmind.recording.NotificationUtils.NOTIF_ID
import com.example.twinmind.work.FinalizeAndTranscribeWorker
import com.example.twinmind.work.UploadTranscribeWorker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class RecordingService : Service() {companion object {
    const val ACTION_START = "ACTION_START"
    const val ACTION_PAUSE = "ACTION_PAUSE"
    const val ACTION_RESUME = "ACTION_RESUME"
    const val ACTION_STOP = "ACTION_STOP"
    const val EXTRA_SESSION_ID = "EXTRA_SESSION_ID"
}

    @Inject
    lateinit var db: AppDatabase
    @Inject
    lateinit var workManager: WorkManager

    private var sessionId: String? = null
    private var audioRecorder: AudioRecorder? = null
    private var timerJob: Job? = null
    private var status: String = "Stopped"

    private val audioManager by lazy { getSystemService(AUDIO_SERVICE) as AudioManager }
    private var focusChangeListener: AudioManager.OnAudioFocusChangeListener? = null

    override fun onCreate() {
        super.onCreate()
        NotificationUtils.createChannel(this)
        registerReceivers()
        setupAudioFocusListener()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                sessionId = intent.getStringExtra(EXTRA_SESSION_ID) ?: UUID.randomUUID().toString()
                startSession()
            }
            ACTION_PAUSE -> pauseSession("Paused by user")
            ACTION_RESUME -> resumeSession()
            ACTION_STOP -> stopSession()
        }
        return START_STICKY
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private fun startSession() {
        if (sessionId == null) sessionId = UUID.randomUUID().toString()
        CoroutineScope(Dispatchers.IO).launch {
            db.sessionDao().insert(SessionEntity(sessionId = sessionId!!, startedAt = System.currentTimeMillis(), status = "RECORDING"))
        }

        audioRecorder = AudioRecorder()
        CoroutineScope(Dispatchers.IO).launch {
            // 2. Pass the correct arguments to startRecording and fix the lambda
            audioRecorder?.startRecording(this@RecordingService) { audioData ->
                Timber.d("Received audio data of size: ${audioData.size}")
                // NOTE: The lambda now only provides a ByteArray.
                // The logic for handling file chunks, start time, etc.,
                // must be managed within the AudioRecorder class itself.
                // For now, we will just log the data receipt.
                // If you need to save chunks, that logic should be moved into AudioRecorder.
            }
        }

        startForeground(NOTIF_ID, NotificationUtils.buildForegroundNotification(this, "Recording...", "Recording in progress"))
        status = "Recording"
        startTimer()
    }

    private fun pauseSession(reason: String) {
        audioRecorder?.stopRecording()
        CoroutineScope(Dispatchers.IO).launch {
            sessionId?.let { db.sessionDao().updateStatus(it, "PAUSED", null) }
        }
        status = reason
        updateNotification("Paused", reason)
        stopTimer()
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private fun resumeSession() {
        audioRecorder = AudioRecorder()
        CoroutineScope(Dispatchers.IO).launch {
            // 2. Pass the correct arguments to startRecording and fix the lambda
            audioRecorder?.startRecording(this@RecordingService) { audioData ->
                Timber.d("Received audio data on resume of size: ${audioData.size}")
                // See note in startSession() about the change in logic.
            }
        }

        CoroutineScope(Dispatchers.IO).launch {
            sessionId?.let { db.sessionDao().updateStatus(it, "RECORDING", null) }
        }
        status = "Recording"
        updateNotification("Recording", "Recording resumed")
        startTimer()
    }

    private fun stopSession() {
        audioRecorder?.stopRecording()
        CoroutineScope(Dispatchers.IO).launch {
            sessionId?.let { db.sessionDao().updateStatus(it, "STOPPED", System.currentTimeMillis()) }
        }
        status = "Stopped"
        updateNotification("Stopped", "Recording stopped")
        stopForeground(true)
        stopSelf()
        stopTimer()
        sessionId?.let { enqueueFinalizeWorker(it) }
    }

    private fun enqueueUploadTranscribe(chunk: ChunkEntity) {
        val w = OneTimeWorkRequestBuilder<UploadTranscribeWorker>()
            .setInputData(workDataOf("chunkId" to chunk.chunkId, "filePath" to chunk.filePath, "sessionId" to chunk.sessionId, "sequenceIndex" to chunk.sequenceIndex))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10_000, java.util.concurrent.TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueue(w)
    }

    private fun enqueueFinalizeWorker(sessionId: String) {
        val w = OneTimeWorkRequestBuilder<FinalizeAndTranscribeWorker>()
            .setInputData(workDataOf("sessionId" to sessionId))
            .build()
        workManager.enqueue(w)
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = CoroutineScope(Dispatchers.Main).launch {
            while (isActive) {
                delay(1000)
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun updateNotification(title: String, content: String) {
        val n = NotificationUtils.buildForegroundNotification(this, title, content, emptyList())
        val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        nm.notify(NOTIF_ID, n)
    }

    private fun registerReceivers() {
        val filter = IntentFilter()
        filter.addAction(Intent.ACTION_HEADSET_PLUG)
        registerReceiver(headsetReceiver, filter)
    }

    private val headsetReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateNotification("Recording", "Microphone source changed")
        }
    }

    private fun setupAudioFocusListener() {
        focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
            when (focusChange) {
                AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                    pauseSession("Paused - Audio focus lost")
                }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    if (ActivityCompat.checkSelfPermission(
                            this,
                            Manifest.permission.RECORD_AUDIO
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        return@OnAudioFocusChangeListener
                    }
                    resumeSession()
                }
            }
        }
        audioManager.requestAudioFocus(focusChangeListener, AudioManager.STREAM_VOICE_CALL, AudioManager.AUDIOFOCUS_GAIN)
    }

    override fun onDestroy() {
        super.onDestroy()
        try { unregisterReceiver(headsetReceiver) } catch (_: Throwable) {}
        try { audioManager.abandonAudioFocus(focusChangeListener) } catch (_: Throwable) {}
    }
}