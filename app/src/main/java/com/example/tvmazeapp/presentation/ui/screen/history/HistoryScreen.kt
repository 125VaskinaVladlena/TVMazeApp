package com.example.tvmazeapp.presentation.ui.screen.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.tvmazeapp.domain.model.HistoryStatus
import com.example.tvmazeapp.domain.model.SearchHistoryEntry
import com.example.tvmazeapp.util.QueryParams
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenShow: (Int) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val items by viewModel.items.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search history") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("history_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (items.isEmpty()) {
                Text(
                    text = "No history yet",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .testTag("history_empty")
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("history_list"),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp)
                ) {
                    items(items, key = { it.id }) { entry ->
                        HistoryItemRow(
                            entry = entry,
                            onRetry = { viewModel.retry(entry.id) },
                            onOpen = { entry.resultId?.let(onOpenShow) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItemRow(
    entry: SearchHistoryEntry,
    onRetry: () -> Unit,
    onOpen: () -> Unit
) {
    val query = QueryParams.decode(entry.queryParams) ?: entry.queryParams
    val timeText = SimpleDateFormat("dd.MM HH:mm", Locale.getDefault()).format(Date(entry.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("history_item_${entry.id}"),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(query, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("at $timeText", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Status: ${entry.status.label()}",
                color = entry.status.color(),
                modifier = Modifier.testTag("history_status_${entry.id}")
            )
            entry.errorMessage?.takeIf { it.isNotBlank() }?.let {
                Text("Error: $it", style = MaterialTheme.typography.bodySmall)
            }
            androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.End) {
                if (entry.status == HistoryStatus.FAILED) {
                    TextButton(
                        onClick = onRetry,
                        modifier = Modifier.testTag("history_retry_${entry.id}")
                    ) { Text("Retry") }
                }
                if (entry.status == HistoryStatus.SUCCESS && entry.resultId != null) {
                    TextButton(
                        onClick = onOpen,
                        modifier = Modifier.testTag("history_open_${entry.id}")
                    ) { Text("Open") }
                }
            }
        }
    }
}

private fun HistoryStatus.label(): String = when (this) {
    HistoryStatus.PENDING -> "Pending"
    HistoryStatus.IN_PROGRESS -> "In progress"
    HistoryStatus.SUCCESS -> "Success"
    HistoryStatus.FAILED -> "Failed"
}

private fun HistoryStatus.color(): Color = when (this) {
    HistoryStatus.PENDING -> Color(0xFF9E9E9E)
    HistoryStatus.IN_PROGRESS -> Color(0xFF1976D2)
    HistoryStatus.SUCCESS -> Color(0xFF388E3C)
    HistoryStatus.FAILED -> Color(0xFFD32F2F)
}
