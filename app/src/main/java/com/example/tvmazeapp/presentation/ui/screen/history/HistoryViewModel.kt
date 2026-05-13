package com.example.tvmazeapp.presentation.ui.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tvmazeapp.data.worker.WorkScheduler
import com.example.tvmazeapp.domain.model.SearchHistoryEntry
import com.example.tvmazeapp.domain.usecase.ObserveSearchHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    observeHistory: ObserveSearchHistoryUseCase,
    private val workScheduler: WorkScheduler
) : ViewModel() {

    val items: StateFlow<List<SearchHistoryEntry>> = observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun retry(historyId: Long) {
        workScheduler.enqueueDataFetch(historyId)
    }
}
