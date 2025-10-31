package com.example.twinmind.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A repository that handles data operations for recordings, sessions, and transcripts.
 * It acts as a single source of truth by abstracting the data source (the Room database)
 * from the ViewModels.
 *
 * @property db The application's Room database instance, injected by Hilt.
 */
@Singleton
class RecordingRepository @Inject constructor(
    private val db: AppDatabase
) {

    /**
     * Retrieves a flow of all recording sessions from the database, ordered by start time.
     */
    fun getAllSessions(): Flow<List<SessionEntity>> = db.sessionDao().getSessionsFlow()

    /**
     * Creates and inserts a new session into the database with a "RECORDING" status.
     *
     * @param id The unique identifier for the new session.
     */
    suspend fun addSession(id: String) {
        val newSession = SessionEntity(
            sessionId = id,
            status = "RECORDING",
            startedAt = System.currentTimeMillis()
        )
        db.sessionDao().insert(newSession)
    }

    /**
     * Retrieves the transcript for a specific session as a Flow.
     *
     * @param sessionId The ID of the session to get the transcript for.
     */
    fun getTranscriptForSession(sessionId: String): Flow<TranscriptEntity?> =
        db.transcriptDao().getTranscriptForSession(sessionId)

}
