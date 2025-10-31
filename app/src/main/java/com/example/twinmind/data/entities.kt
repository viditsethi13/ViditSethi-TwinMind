package com.example.twinmind.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val sessionId: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    val status: String = "RECORDING" // RECORDING, PAUSED, STOPPED
)

@Entity(tableName = "chunks")
data class ChunkEntity(
    @PrimaryKey val chunkId: String,
    val sessionId: String,
    val filePath: String,
    val startTimeMs: Long,
    val durationMs: Long,
    val sequenceIndex: Int,
    val uploaded: Boolean = false,
    val transcribed: Boolean = false,
    val finalised: Boolean = false
)

@Entity(tableName = "transcripts")
data class TranscriptEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val chunkId: String,
    val text: String,
    val seqIndex: Int,
    val timestampMs: Long
)

@Entity(tableName = "summaries")
data class SummaryEntity(
    @PrimaryKey val sessionId: String,
    val title: String? = null,
    val summary: String? = null,
    val actionItems: String? = null,
    val keyPoints: String? = null,
    val status: String = "PENDING" // PENDING, GENERATING, DONE, ERROR
)

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey val id: String,
    val filePath: String,
    val timestamp: Long
)