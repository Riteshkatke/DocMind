package com.docmind.presentation.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.docmind.data.local.ChatMessageEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(documentId: Long, onBack: () -> Unit, viewModel: ChatViewModel = hiltViewModel()) {
    LaunchedEffect(documentId) { viewModel.bind(documentId) }
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val sending by viewModel.isSending.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    var question by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex) }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Ask AI") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back") } })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("Ask about this document", style = MaterialTheme.typography.headlineMedium)
                    Text("Answers are grounded in the pages DocMind has extracted.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                }
                if (messages.isEmpty()) {
                    item { Suggestion("What is this PDF about?", onClick = { question = "What is this PDF about?" }) }
                    item { Suggestion("What are the key conclusions?", onClick = { question = "What are the key conclusions?" }) }
                    item { Suggestion("Explain this document in simple English.", onClick = { question = "Explain this document in simple English." }) }
                }
                items(messages, key = { it.id }) { message -> ChatBubble(message) }
                if (sending) item { CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp) }
                error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = question, onValueChange = { question = it }, modifier = Modifier.weight(1f), placeholder = { Text("Ask a question…") }, maxLines = 4, shape = RoundedCornerShape(18.dp))
                IconButton(onClick = { viewModel.ask(question); question = "" }, enabled = question.isNotBlank() && !sending) { Icon(Icons.Outlined.Send, contentDescription = "Send") }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessageEntity) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
        Surface(shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp), color = MaterialTheme.colorScheme.primaryContainer) { Text(message.message, modifier = Modifier.padding(14.dp)) }
        Surface(shape = RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp), color = MaterialTheme.colorScheme.surfaceVariant) { Text(message.response, modifier = Modifier.padding(14.dp)) }
    }
}

@Composable
private fun Suggestion(text: String, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(14.dp), tonalElevation = 1.dp, modifier = Modifier.fillMaxWidth()) { Text(text, modifier = Modifier.padding(14.dp), color = MaterialTheme.colorScheme.primary) }
}
