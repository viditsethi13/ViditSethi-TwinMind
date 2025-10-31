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
import com.example.twinmind.data.TranscriptEntity

class FinalizeAndTranscribeWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val db: AppDatabase,
    private val api: TranscriptionApi
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val sessionId = inputData.getString("sessionId") ?: return Result.failure()
        try {
            val pending = db.chunkDao().getPendingUploads().filter { it.sessionId == sessionId }
            for (chunk in pending) {
                val file = File(chunk.filePath)
                if (!file.exists()) return Result.retry()
                val resp = api.transcribeChunk(file, chunk.sessionId, chunk.sequenceIndex)
                if (!resp.success) return Result.retry()
                db.transcriptDao().insert(TranscriptEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    sessionId = chunk.sessionId,
                    chunkId = chunk.chunkId,
                    text = resp.text,
                    seqIndex = chunk.sequenceIndex,
                    timestampMs = System.currentTimeMillis()
                ))
                db.chunkDao().setUploaded(chunk.chunkId, true)
            }
            // trigger summary generation
            val work = androidx.work.OneTimeWorkRequestBuilder<SummaryGenerationWorker>()
                .setInputData(androidx.work.workDataOf("sessionId" to sessionId)).build()
            androidx.work.WorkManager.getInstance(applicationContext).enqueue(work)
            return Result.success()
        } catch (t: Throwable) {
            Timber.w(t)
            return Result.retry()
        }
    }
}