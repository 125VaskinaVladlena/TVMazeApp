package com.example.tvmazeapp.presentation.ui.screen.search

import app.cash.turbine.test
import com.example.tvmazeapp.MainCoroutineRule
import com.example.tvmazeapp.data.worker.WorkScheduler
import com.example.tvmazeapp.domain.model.Resource
import com.example.tvmazeapp.domain.model.Show
import com.example.tvmazeapp.domain.usecase.EnqueueOfflineSearchUseCase
import com.example.tvmazeapp.domain.usecase.SearchShowsUseCase
import com.example.tvmazeapp.domain.usecase.ValidateQueryUseCase
import com.example.tvmazeapp.util.NetworkMonitor
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainRule = MainCoroutineRule()

    private val searchShows: SearchShowsUseCase = mockk()
    private val enqueueOffline: EnqueueOfflineSearchUseCase = mockk()
    private val workScheduler: WorkScheduler = mockk(relaxed = true)
    private val networkMonitor: NetworkMonitor = mockk()
    private val validate = ValidateQueryUseCase()

    private fun newViewModel() = SearchViewModel(
        searchShows = searchShows,
        validateQuery = validate,
        enqueueOffline = enqueueOffline,
        workScheduler = workScheduler,
        networkMonitor = networkMonitor
    )

    private val sample = Show(
        id = 1, name = "Sherlock", language = "en",
        genres = listOf("Drama"), status = "Ended",
        premiered = "2010-07-25", rating = 8.9, summary = null,
        imageMedium = null, imageOriginal = null, officialSite = null
    )

    @Test
    fun `online search transitions through loading then success`() = runTest {
        every { networkMonitor.isOnline() } returns true
        coEvery { searchShows("Sherlock") } returns Resource.Success(listOf(sample))

        val vm = newViewModel()
        vm.uiState.test {
            assertThat(awaitItem().query).isEmpty()

            vm.onQueryChange("Sherlock")
            assertThat(awaitItem().query).isEqualTo("Sherlock")

            vm.onSearch()
            // Loading
            val loading = awaitItem()
            assertThat(loading.isLoading).isTrue()

            advanceUntilIdle()
            // Success
            val success = awaitItem()
            assertThat(success.isLoading).isFalse()
            assertThat(success.results).containsExactly(sample)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `online search with error sets errorMessage`() = runTest {
        every { networkMonitor.isOnline() } returns true
        coEvery { searchShows(any()) } returns Resource.Error("bad request")

        val vm = newViewModel()
        vm.onQueryChange("foo")
        vm.onSearch()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertThat(state.errorMessage).isEqualTo("bad request")
        assertThat(state.results).isEmpty()
    }

    @Test
    fun `offline search enqueues a worker and shows info message`() = runTest {
        every { networkMonitor.isOnline() } returns false
        coEvery { enqueueOffline("Sherlock") } returns 7L

        val vm = newViewModel()
        vm.onQueryChange("Sherlock")
        vm.onSearch()
        advanceUntilIdle()

        coVerify(exactly = 1) { enqueueOffline("Sherlock") }
        coVerify(exactly = 1) { workScheduler.enqueueDataFetch(7L) }

        val state = vm.uiState.value
        assertThat(state.isOffline).isTrue()
        assertThat(state.infoMessage).contains("7")
    }

    @Test
    fun `invalid query is rejected without calling network`() = runTest {
        every { networkMonitor.isOnline() } returns true

        val vm = newViewModel()
        vm.onQueryChange("   ")
        vm.onSearch()

        coVerify(exactly = 0) { searchShows(any()) }
        assertThat(vm.uiState.value.errorMessage).isNotNull()
    }

    @Test
    fun `submitExternalQuery accepts pre-validated text and triggers search`() = runTest {
        every { networkMonitor.isOnline() } returns true
        coEvery { searchShows("Friends") } returns Resource.Success(emptyList())

        val vm = newViewModel()
        vm.submitExternalQuery("Friends")
        advanceUntilIdle()

        coVerify(exactly = 1) { searchShows("Friends") }
        assertThat(vm.uiState.value.query).isEqualTo("Friends")
    }

    @Test
    fun `submitExternalQuery rejects invalid input`() = runTest {
        every { networkMonitor.isOnline() } returns true

        val vm = newViewModel()
        vm.submitExternalQuery("")

        coVerify(exactly = 0) { searchShows(any()) }
        assertThat(vm.uiState.value.errorMessage).isNotNull()
    }
}
