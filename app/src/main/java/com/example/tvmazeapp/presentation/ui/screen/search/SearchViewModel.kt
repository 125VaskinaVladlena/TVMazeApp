package com.example.tvmazeapp.presentation.ui.screen.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tvmazeapp.data.worker.WorkScheduler
import com.example.tvmazeapp.domain.model.Resource
import com.example.tvmazeapp.domain.usecase.EnqueueOfflineSearchUseCase
import com.example.tvmazeapp.domain.usecase.SearchShowsUseCase
import com.example.tvmazeapp.domain.usecase.ValidateQueryUseCase
import com.example.tvmazeapp.util.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Drives the search screen.
 *
 * Online flow: validate → SearchShowsUseCase (which already does cache fallback).
 * Offline flow: validate → EnqueueOfflineSearchUseCase → WorkScheduler.
 */
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchShows: SearchShowsUseCase,
    private val validateQuery: ValidateQueryUseCase,
    private val enqueueOffline: EnqueueOfflineSearchUseCase,
    private val workScheduler: WorkScheduler,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value, errorMessage = null, infoMessage = null) }
    }

    /**
     * Pre-fills the query (e.g. from a deep link or share target) and immediately
     * triggers a search.
     */
    fun submitExternalQuery(raw: String) {
        when (val result = validateQuery(raw)) {
            is ValidateQueryUseCase.Result.Invalid -> {
                _uiState.update { it.copy(query = raw, errorMessage = result.reason) }
            }
            is ValidateQueryUseCase.Result.Valid -> {
                _uiState.update { it.copy(query = result.query) }
                onSearch()
            }
        }
    }

    fun onSearch() {
        val raw = _uiState.value.query
        when (val v = validateQuery(raw)) {
            is ValidateQueryUseCase.Result.Invalid -> {
                _uiState.update { it.copy(errorMessage = v.reason) }
                return
            }
            is ValidateQueryUseCase.Result.Valid -> {
                if (!networkMonitor.isOnline()) {
                    enqueueOfflineSearch(v.query)
                } else {
                    runOnlineSearch(v.query)
                }
            }
        }
    }

    private fun runOnlineSearch(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null, isOffline = false) }
            when (val res = searchShows(query)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, results = res.data, errorMessage = null)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, results = emptyList(), errorMessage = res.message)
                }
                Resource.Loading -> { /* not used here */ }
            }
        }
    }

    private fun enqueueOfflineSearch(query: String) {
        viewModelScope.launch {
            val historyId = enqueueOffline(query)
            workScheduler.enqueueDataFetch(historyId)
            _uiState.update {
                it.copy(
                    isOffline = true,
                    infoMessage = "Queued — will load when online (id $historyId)"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}
