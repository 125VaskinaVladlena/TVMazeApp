package com.example.tvmazeapp.domain.usecase

import com.example.tvmazeapp.domain.model.HistoryStatus
import com.example.tvmazeapp.domain.model.SearchHistoryEntry
import com.example.tvmazeapp.domain.repository.SearchHistoryRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Test

class EnqueueOfflineSearchUseCaseTest {

    private val repo: SearchHistoryRepository = mockk(relaxed = true)
    private val useCase = EnqueueOfflineSearchUseCase(repo)

    @Test
    fun `inserts a PENDING entry with serialised query and returns the new id`() = runTest {
        val captured = slot<SearchHistoryEntry>()
        coEvery { repo.insert(capture(captured)) } returns 42L

        val id = useCase("Sherlock")

        assertThat(id).isEqualTo(42L)
        coVerify(exactly = 1) { repo.insert(any()) }

        val entry = captured.captured
        assertThat(entry.status).isEqualTo(HistoryStatus.PENDING)
        assertThat(entry.queryParams).contains("\"query\":\"Sherlock\"")
        assertThat(entry.timestamp).isGreaterThan(0L)
    }

    @Test
    fun `query containing quotes is escaped`() = runTest {
        val captured = slot<SearchHistoryEntry>()
        coEvery { repo.insert(capture(captured)) } returns 1L

        useCase("foo\"bar")

        // Expect the JSON to remain syntactically valid
        assertThat(captured.captured.queryParams).contains("foo\\\"bar")
    }
}
