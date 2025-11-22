package com.example.tatatask.presentation.viewmodel

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tatatask.data.model.RandomTextItem
import com.example.tatatask.data.repository.TextRepository
import com.example.tatatask.presentation.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TextViewModel @Inject constructor(
    private val repository: TextRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> get() = _uiState

    private val _items = mutableListOf<RandomTextItem>()
    val items: List<RandomTextItem> get() = _items

    fun loadAllState() {
        Log.d("TextViewModel", "loadAllState() called, items=${_items.size}")
        _uiState.value = if (_items.isEmpty()) UiState.Idle
        else UiState.Success(_items.toList())
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun generate(maxLength: Int) {
        Log.d("TextViewModel", "generate() called with maxLength=$maxLength")

        viewModelScope.launch {
            _uiState.value = UiState.Loading

            val item = repository.generateRandom(maxLength)

            if (item != null) {
                Log.d("TextViewModel", "Generated item = $item")
                _items.add(0, item)
                _uiState.value = UiState.Success(_items.toList())
            } else {
                Log.e("TextViewModel", "Failed to generate item, setting Error state")
                _uiState.value = UiState.Error("Failed to read provider data.")
            }
        }
    }

    fun deleteSingle(localId: Long) {
        Log.d("TextViewModel", "deleteSingle() called for localId=$localId")

        viewModelScope.launch {
            val before = _items.size
            _items.removeAll { it.localId == localId }
            val after = _items.size

            Log.d("TextViewModel", "Items removed = ${before - after}")

            _uiState.value = UiState.Success(_items.toList())
        }
    }

    fun clearAll() {
        Log.d("TextViewModel", "clearAll() called, removing ${_items.size} items")

        viewModelScope.launch {
            _items.clear()
            _uiState.value = UiState.Idle
        }
    }
}