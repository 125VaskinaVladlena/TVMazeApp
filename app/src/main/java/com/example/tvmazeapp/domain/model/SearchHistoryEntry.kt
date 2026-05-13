package com.example.tvmazeapp.domain.model

enum class HistoryStatus { PENDING, IN_PROGRESS, SUCCESS, FAILED }

/**
 * Domain model for an entry in the search history table.
 *
 * Mirrors the search_history table required by Part 2 of the lab:
 * id, query_params, timestamp, status, result_id.
 */
data class SearchHistoryEntry(
    val id: Long = 0,
    val queryParams: String,           // JSON-serialized query parameters
    val timestamp: Long,
    val status: HistoryStatus,
    val resultId: Int? = null,         // Foreign key into the show cache
    val errorMessage: String? = null
)
