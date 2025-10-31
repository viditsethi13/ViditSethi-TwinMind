package com.example.twinmind.repository

import kotlinx.coroutines.delay
import java.io.File
import java.util.UUID
import kotlin.random.Random
import timber.log.Timber

class MockTranscriptionApi : TranscriptionApi {
    // Mock transcribe: read file length to create deterministic "transcript"
    override suspend fun transcribeChunk(file: File, sessionId: String, sequenceIndex: Int): TranscriptionResponse {
        // simulate network + processing
        Timber.d("MockTranscriptionApi: transcribing ${file.absolutePath}")
        delay(1200L + Random.nextLong(0, 800))
        val pseudoText = "Transcript for session:$sessionId seq:$sequenceIndex id:${UUID.randomUUID().toString().take(6)} length:${file.length()}"
        return TranscriptionResponse(true, pseudoText)
    }
}