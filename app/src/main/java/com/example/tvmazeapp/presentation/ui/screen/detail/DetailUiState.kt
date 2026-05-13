package com.example.tvmazeapp.presentation.ui.screen.detail

import com.example.tvmazeapp.domain.model.Show

data class DetailUiState(
    val isLoading: Boolean = false,
    val show: Show? = null,
    val errorMessage: String? = null
)
