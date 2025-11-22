package com.example.tatatask.presentation.screen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tatatask.presentation.components.*
import com.example.tatatask.presentation.state.UiState
import com.example.tatatask.presentation.viewmodel.TextViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun textScreen(viewModel: TextViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var lengthInput by remember { mutableStateOf("10") }

    LaunchedEffect(Unit) {
        viewModel.loadAllState()
    }

    Scaffold(
        topBar = { headerSection() },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.clearAll() }) {
                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear all")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = lengthInput,
                    onValueChange = { new ->
                        // allow only numbers
                        if (new.all { it.isDigit() }) lengthInput = new
                    },
                    label = { Text("Max length") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                Button(onClick = {
                    val length = lengthInput.toIntOrNull() ?: 0
                    if (length > 0) viewModel.generate(length)
                }) {
                    Text("Generate")
                }
            }

            when (uiState) {
                UiState.Idle -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Press Generate to get a random string")
                    }
                }
                UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    errorSection(message = (uiState as UiState.Error).message) {
                        viewModel.loadAllState()
                    }
                }
                is UiState.Success -> {
                    val list = (uiState as UiState.Success).list
                    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                        items(list) { item ->
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
                            ) {
                                dataCard(item = item, onDelete = { id -> viewModel.deleteSingle(id) })
                            }
                        }
                    }
                }
            }
        }
    }
}
