package com.example.tvmazeapp.domain.repository

import com.example.tvmazeapp.domain.model.HistoryStatus
import com.example.tvmazeapp.domain.model.SearchHistoryEntry
import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    fun observeAll(): Flow<List<SearchHistoryEntry>>
    suspend fun getById(id: Long): SearchHistoryEntry?
    suspend fun insert(entry: SearchHistoryEntry): Long
    suspend fun updateStatus(id: Long, status: HistoryStatus, resultId: Int? = null, errorMessage: String? = null)
    suspend fun delete(id: Long)
}
