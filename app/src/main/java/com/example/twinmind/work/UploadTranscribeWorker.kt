package com.example.twinmind.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.twinmind.data.AppDatabase
import com.example.twinmind.repository.TranscriptionApi
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber
import java.io.File

class UploadTranscribeWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val db: AppDatabase,
    private val api: TranscriptionApi
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val chunkId = inputData.getString("chunkId") ?: return Result.failure()
        val filePath = inputData.getString("filePath") ?: return Result.failure()
        val sessionId = inputData.getString("sessionId") ?: return Result.failure()
        val sequenceIndex = inputData.getInt("sequenceIndex", 0)
        try {
            val file = File(filePath)
            if (!file.exists()) return Result.retry()
            val resp = api.transcribeChunk(file, sessionId, sequenceIndex)
            if (!resp.success) return Result.retry()
            // save transcript
            db.transcriptDao().insert(com.example.twinmind.data.TranscriptEntity(
                id = java.util.UUID.randomUUID().toString(),
                sessionId = sessionId,
                chunkId = chunkId,
                text = resp.text,
                seqIndex = sequenceIndex,
                timestampMs = System.currentTimeMillis()
            ))
            db.chunkDao().setUploaded(chunkId, true)
            Timber.d("Transcription saved for chunk $chunkId")
            return Result.success()
        } catch (t: Throwable) {
            Timber.w(t)
            return Result.retry()
        }
    }
}