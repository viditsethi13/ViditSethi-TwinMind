package com.example.twinmind.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that handles all data operations related to Summaries.
 * It acts as a single source of truth for summary data.
 * The ViewModel will interact with this repository instead of the DAO directly.
 */
@Singleton // Ensures only one instance of this repository exists in the app.
class SummaryRepository @Inject constructor(
    private val summaryDao: SummaryDao // Hilt will provide the SummaryDao instance.
) {

    /**
     * Retrieves a summary for a given session ID as a Flow.
     * The Flow will automatically emit new values if the summary data changes in the database.
     *
     * @param sessionId The unique identifier for the session.
     * @return A Flow that emits the SummaryEntity, or null if it doesn't exist.
     */
    fun getSummaryFlow(sessionId: String): Flow<SummaryEntity?> {
        return summaryDao.getSummary(sessionId)
    }

    // You can add other summary-related functions here in the future,
    // such as functions to update or delete summaries.
}
