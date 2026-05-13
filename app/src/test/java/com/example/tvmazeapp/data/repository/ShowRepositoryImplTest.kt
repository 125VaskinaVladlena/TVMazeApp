package com.example.tvmazeapp.data.repository

import com.example.tvmazeapp.data.local.dao.ShowDao
import com.example.tvmazeapp.data.local.entity.ShowEntity
import com.example.tvmazeapp.data.remote.api.TVMazeApi
import com.example.tvmazeapp.data.remote.dto.ImageDto
import com.example.tvmazeapp.data.remote.dto.RatingDto
import com.example.tvmazeapp.data.remote.dto.SearchResultDto
import com.example.tvmazeapp.data.remote.dto.ShowDto
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.IOException

class ShowRepositoryImplTest {

    private val api: TVMazeApi = mockk()
    private val dao: ShowDao = mockk(relaxed = true)
    private val repo = ShowRepositoryImpl(api, dao)

    private val dto = ShowDto(
        id = 1, name = "Sherlock", language = "en",
        genres = listOf("Drama"), status = "Ended", premiered = "2010-07-25",
        officialSite = null, rating = RatingDto(8.9),
        image = ImageDto(medium = "url", original = "url2"),
        summary = "<p>About a detective.</p>"
    )
    private val entity = ShowEntity(
        id = 1, name = "Sherlock", language = "en",
        genresCsv = "Drama", status = "Ended", premiered = "2010-07-25",
        rating = 8.9, summary = "<p>About.</p>",
        imageMedium = "url", imageOriginal = "url2", officialSite = null,
        queryKey = "sherlock", cachedAt = 0L
    )

    @Test
    fun `searchShowsRemote inserts results into cache and returns mapped domain models`() = runTest {
        coEvery { api.searchShows("Sherlock") } returns listOf(SearchResultDto(score = 1.0, show = dto))

        val result = repo.searchShowsRemote("Sherlock")

        assertThat(result).hasSize(1)
        assertThat(result.first().name).isEqualTo("Sherlock")
        coVerify { dao.deleteByQuery("sherlock") }
        coVerify { dao.insertAll(any()) }
    }

    @Test
    fun `searchShowsWithFallback returns cache on network failure`() = runTest {
        coEvery { api.searchShows(any()) } throws IOException("no net")
        coEvery { dao.getByQuery("sherlock") } returns listOf(entity)

        val result = repo.searchShowsWithFallback("Sherlock")

        assertThat(result).hasSize(1)
        assertThat(result.first().id).isEqualTo(1)
    }

    @Test(expected = IOException::class)
    fun `searchShowsWithFallback rethrows when network fails AND cache empty`() = runTest {
        coEvery { api.searchShows(any()) } throws IOException("no net")
        coEvery { dao.getByQuery(any()) } returns emptyList()

        repo.searchShowsWithFallback("Sherlock")
    }

    @Test
    fun `getShowById prefers cache over network`() = runTest {
        coEvery { dao.getById(1) } returns entity

        val show = repo.getShowById(1)

        assertThat(show).isNotNull()
        assertThat(show!!.id).isEqualTo(1)
        coVerify(exactly = 0) { api.getShow(any()) }
    }

    @Test
    fun `getShowById falls back to network when cache miss`() = runTest {
        coEvery { dao.getById(1) } returns null
        coEvery { api.getShow(1) } returns dto

        val show = repo.getShowById(1)

        assertThat(show).isNotNull()
        assertThat(show!!.name).isEqualTo("Sherlock")
    }

    @Test
    fun `getShowById returns null when both cache and network fail`() = runTest {
        coEvery { dao.getById(2) } returns null
        coEvery { api.getShow(2) } throws IOException("offline")

        val show = repo.getShowById(2)

        assertThat(show).isNull()
    }
}
