package com.example.tatatask.presentation.state

import com.example.tatatask.data.model.RandomTextItem

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val list: List<RandomTextItem>) : UiState()
    data class Error(val message: String) : UiState()
}
