package com.example.tvmazeapp.presentation.ui.screen.search

import com.example.tvmazeapp.domain.model.Show

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<Show> = emptyList(),
    val errorMessage: String? = null,
    val infoMessage: String? = null,        // e.g. "queued for background loading"
    val isOffline: Boolean = false
)
