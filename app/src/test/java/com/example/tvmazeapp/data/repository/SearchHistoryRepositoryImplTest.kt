package com.example.tvmazeapp.data.repository

import app.cash.turbine.test
import com.example.tvmazeapp.data.local.dao.SearchHistoryDao
import com.example.tvmazeapp.data.local.entity.SearchHistoryEntity
import com.example.tvmazeapp.domain.model.HistoryStatus
import com.example.tvmazeapp.domain.model.SearchHistoryEntry
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SearchHistoryRepositoryImplTest {

    private val dao: SearchHistoryDao = mockk(relaxed = true)
    private val repo = SearchHistoryRepositoryImpl(dao)

    @Test
    fun `observeAll maps entities to domain models`() = runTest {
        val entity = SearchHistoryEntity(
            id = 1, queryParams = "{\"query\":\"foo\"}",
            timestamp = 1000L, status = HistoryStatus.SUCCESS,
            resultId = 42, errorMessage = null
        )
        coEvery { dao.observeAll() } returns flowOf(listOf(entity))

        repo.observeAll().test {
            val list = awaitItem()
            assertThat(list).hasSize(1)
            val item = list.first()
            assertThat(item.id).isEqualTo(1L)
            assertThat(item.status).isEqualTo(HistoryStatus.SUCCESS)
            assertThat(item.resultId).isEqualTo(42)
            awaitComplete()
        }
    }

    @Test
    fun `insert delegates to dao`() = runTest {
        coEvery { dao.insert(any()) } returns 99L
        val entry = SearchHistoryEntry(
            queryParams = "{}", timestamp = 0L, status = HistoryStatus.PENDING
        )

        val id = repo.insert(entry)

        assertThat(id).isEqualTo(99L)
        coVerify { dao.insert(any()) }
    }

    @Test
    fun `updateStatus forwards arguments`() = runTest {
        repo.updateStatus(1L, HistoryStatus.SUCCESS, 5, null)
        coVerify { dao.updateStatus(1L, HistoryStatus.SUCCESS, 5, null) }
    }
}
