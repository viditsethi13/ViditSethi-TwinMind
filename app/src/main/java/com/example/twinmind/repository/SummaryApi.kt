package com.example.twinmind.repository

import kotlinx.coroutines.flow.Flow

interface SummaryApi {
    /** Streams summary pieces as Flow of SummaryChunk */
    fun streamSummary(sessionId: String, transcript: String): Flow<SummaryChunk>
}

data class SummaryChunk(
    val titlePart: String? = null,
    val summaryPart: String? = null,
    val actionPart: String? = null,
    val keyPart: String? = null,
    val done: Boolean = false
)