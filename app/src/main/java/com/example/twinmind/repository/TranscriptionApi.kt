package com.example.twinmind.repository

import java.io.File

interface TranscriptionApi {
    suspend fun transcribeChunk(file: File, sessionId: String, sequenceIndex: Int): TranscriptionResponse
}

data class TranscriptionResponse(val success: Boolean, val text: String)