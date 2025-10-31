package com.example.twinmind.repository

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random
import timber.log.Timber

class MockSummaryApi : SummaryApi {
    override fun streamSummary(sessionId: String, transcript: String): Flow<SummaryChunk> = flow {
        Timber.d("MockSummaryApi: starting summary for $sessionId")
        // simulate streaming pieces
        emit(SummaryChunk(titlePart = "Meeting summary for session $sessionId\n"))
        delay(400)
        emit(SummaryChunk(summaryPart = "This is an auto-generated summary. It covers the main points and decisions. \n"))
        delay(300)
        emit(SummaryChunk(actionPart = "- Action: Follow up with design team about spec.\n"))
        delay(300)
        emit(SummaryChunk(keyPart = "- Key Point: Timeline is tight; risk identified in integration.\n"))
        delay(200)
        // simulate multiple small chunks
        for (i in 0 until 3) {
            emit(SummaryChunk(summaryPart = " More detail chunk ${i+1}."))
            delay(250 + Random.nextLong(0, 150))
        }
        emit(SummaryChunk(done = true))
    }
}