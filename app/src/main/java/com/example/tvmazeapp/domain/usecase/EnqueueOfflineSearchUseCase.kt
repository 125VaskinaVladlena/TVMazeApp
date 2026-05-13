package com.example.tvmazeapp.domain.usecase

import com.example.tvmazeapp.domain.model.HistoryStatus
import com.example.tvmazeapp.domain.model.SearchHistoryEntry
import com.example.tvmazeapp.domain.repository.SearchHistoryRepository
import javax.inject.Inject

/**
 * Inserts a PENDING history entry for the given query and returns its row id.
 * The id is later used to enqueue a WorkManager job.
 */
class EnqueueOfflineSearchUseCase @Inject constructor(
    private val historyRepository: SearchHistoryRepository
) {
    suspend operator fun invoke(query: String): Long {
        val entry = SearchHistoryEntry(
            queryParams = """{"query":"${escapeJson(query)}"}""",
            timestamp = System.currentTimeMillis(),
            status = HistoryStatus.PENDING
        )
        return historyRepository.insert(entry)
    }

    private fun escapeJson(input: String): String =
        input.replace("\\", "\\\\").replace("\"", "\\\"")
}
