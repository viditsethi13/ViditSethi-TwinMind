package com.example.twinmind.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SessionEntity)

    @Query("UPDATE sessions SET status = :status, endedAt = :endedAt WHERE sessionId = :id")
    suspend fun updateStatus(id: String, status: String, endedAt: Long?)

    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun getSessionsFlow(): Flow<List<SessionEntity>>
}

@Dao
interface ChunkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chunk: ChunkEntity)

    @Query("SELECT * FROM chunks WHERE sessionId = :sid ORDER BY sequenceIndex ASC")
    fun getChunksFlow(sid: String): Flow<List<ChunkEntity>>

    @Query("SELECT * FROM chunks WHERE uploaded = 0")
    suspend fun getPendingUploads(): List<ChunkEntity>

    @Query("UPDATE chunks SET uploaded = :uploaded WHERE chunkId = :id")
    suspend fun setUploaded(id: String, uploaded: Boolean)
}

@Dao
interface TranscriptDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transcript: TranscriptEntity)

    @Query("SELECT * FROM transcripts WHERE sessionId = :sid ORDER BY seqIndex ASC")
    fun getTranscriptForSession(sid: String): Flow<TranscriptEntity?>

    @Query("SELECT * FROM transcripts WHERE sessionId = :sid ORDER BY seqIndex ASC")
    suspend fun getTranscriptForSessionSync(sid: String): List<TranscriptEntity>
}

@Dao
interface SummaryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(summary: SummaryEntity)

    @Query("SELECT * FROM summaries WHERE sessionId = :sid")
    fun getSummary(sid: String): Flow<SummaryEntity?>

    @Query("SELECT * FROM summaries WHERE sessionId = :sid")
    suspend fun getSummarySync(sid: String): SummaryEntity?
}

@Dao
interface RecordingDao {
    @Query("SELECT * FROM recordings")
    fun getAll(): List<RecordingEntity>

    @Insert
    suspend fun insert(recording: RecordingEntity)
}