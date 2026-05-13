package com.example.tvmazeapp.data.repository

import com.example.tvmazeapp.data.local.dao.SearchHistoryDao
import com.example.tvmazeapp.data.mapper.toDomain
import com.example.tvmazeapp.data.mapper.toEntity
import com.example.tvmazeapp.domain.model.HistoryStatus
import com.example.tvmazeapp.domain.model.SearchHistoryEntry
import com.example.tvmazeapp.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchHistoryRepositoryImpl @Inject constructor(
    private val dao: SearchHistoryDao
) : SearchHistoryRepository {

    override fun observeAll(): Flow<List<SearchHistoryEntry>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): SearchHistoryEntry? =
        dao.getById(id)?.toDomain()

    override suspend fun insert(entry: SearchHistoryEntry): Long =
        dao.insert(entry.toEntity())

    override suspend fun updateStatus(
        id: Long,
        status: HistoryStatus,
        resultId: Int?,
        errorMessage: String?
    ) {
        dao.updateStatus(id, status, resultId, errorMessage)
    }

    override suspend fun delete(id: Long) = dao.delete(id)
}
