package com.example.twinmind.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.twinmind.data.AppDatabase
import com.example.twinmind.repository.SummaryApi
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import timber.log.Timber

class SummaryGenerationWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val db: AppDatabase,
    private val summaryApi: SummaryApi
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val sessionId = inputData.getString(KEY_SESSION_ID) ?: return Result.failure()
        try {
            db.summaryDao().upsert(com.example.twinmind.data.SummaryEntity(
                sessionId = sessionId, title = null, summary = "", actionItems = "", keyPoints = "", status = "GENERATING"
            ))

            val transcripts = db.transcriptDao().getTranscriptForSessionSync(sessionId).joinToString("\n") { it.text }
            summaryApi.streamSummary(sessionId, transcripts).collect { chunk ->
                val cur = db.summaryDao().getSummarySync(sessionId)
                val updated = com.example.twinmind.data.SummaryEntity(
                    sessionId = sessionId,
                    title = (cur?.title ?: "") + (chunk.titlePart ?: ""),
                    summary = (cur?.summary ?: "") + (chunk.summaryPart ?: ""),
                    actionItems = (cur?.actionItems ?: "") + (chunk.actionPart ?: ""),
                    keyPoints = (cur?.keyPoints ?: "") + (chunk.keyPart ?: ""),
                    status = if (chunk.done) "DONE" else "GENERATING"
                )
                db.summaryDao().upsert(updated)
            }
            return Result.success()
        } catch (t: Throwable) {
            Timber.w(t)
            db.summaryDao().upsert(com.example.twinmind.data.SummaryEntity(
                sessionId = sessionId, title = null, summary = null, actionItems = null, keyPoints = null, status = "ERROR"
            ))
            return Result.failure()
        }
    }
    companion object {
        /**
         * The key for passing the session ID to the worker.
         */
        const val KEY_SESSION_ID = "KEY_SESSION_ID"
    }
}