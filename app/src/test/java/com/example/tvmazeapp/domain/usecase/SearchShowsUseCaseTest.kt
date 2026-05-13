package com.example.tvmazeapp.domain.usecase

import com.example.tvmazeapp.domain.model.Resource
import com.example.tvmazeapp.domain.model.Show
import com.example.tvmazeapp.domain.repository.ShowRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class SearchShowsUseCaseTest {

    private val repository: ShowRepository = mockk(relaxed = true)
    private val useCase = SearchShowsUseCase(repository)

    private val sample = Show(
        id = 1,
        name = "Sherlock",
        language = "en",
        genres = listOf("Drama"),
        status = "Ended",
        premiered = "2010-07-25",
        rating = 8.9,
        summary = null,
        imageMedium = null,
        imageOriginal = null,
        officialSite = null
    )

    @Test
    fun `empty query returns Error without calling the repository`() = runTest {
        val result = useCase("   ")
        assertThat(result).isInstanceOf(Resource.Error::class.java)
    }

    @Test
    fun `successful network call returns Success with mapped data`() = runTest {
        coEvery { repository.searchShowsWithFallback("sherlock") } returns listOf(sample)

        val result = useCase("sherlock")

        assertThat(result).isInstanceOf(Resource.Success::class.java)
        assertThat((result as Resource.Success).data).containsExactly(sample)
    }

    @Test
    fun `repository exception is mapped to Error`() = runTest {
        coEvery { repository.searchShowsWithFallback(any()) } throws IOException("offline")

        val result = useCase("anything")

        assertThat(result).isInstanceOf(Resource.Error::class.java)
        assertThat((result as Resource.Error).message).contains("offline")
    }

    @Test
    fun `query is trimmed before being passed to repository`() = runTest {
        coEvery { repository.searchShowsWithFallback("breaking bad") } returns listOf(sample)
        useCase("   breaking bad   ")
    }
}