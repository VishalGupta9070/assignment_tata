package com.example.tatatask.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tatatask.data.model.RandomTextItem

@Composable
fun dataCard(
    item: RandomTextItem,
    onDelete: (Long) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }

    val elevation by animateDpAsState(
        targetValue = if (pressed) 10.dp else 4.dp,
        label = ""
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Row(modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween) {

            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.value, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Length: ${item.length}", style = MaterialTheme.typography.labelSmall)
                Text("Created: ${item.created}", style = MaterialTheme.typography.labelSmall)
            }

            IconButton(onClick = { onDelete(item.localId) }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete item")
            }
        }
    }
}