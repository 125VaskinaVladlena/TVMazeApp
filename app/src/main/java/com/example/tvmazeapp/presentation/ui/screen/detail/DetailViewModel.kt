package com.example.tvmazeapp.presentation.ui.screen.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tvmazeapp.domain.model.Resource
import com.example.tvmazeapp.domain.usecase.GetShowDetailUseCase
import com.example.tvmazeapp.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getShowDetail: GetShowDetailUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val showId: Int = checkNotNull(savedStateHandle.get<Int>(Routes.ARG_SHOW_ID))

    private val _uiState = MutableStateFlow(DetailUiState(isLoading = true))
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = getShowDetail(showId)) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, show = res.data, errorMessage = null)
                }
                is Resource.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
                Resource.Loading -> Unit
            }
        }
    }
}
