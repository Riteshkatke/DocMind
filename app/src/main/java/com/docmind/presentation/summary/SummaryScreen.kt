package com.docmind.presentation.summary

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.docmind.presentation.pdfdetails.PdfDetailsViewModel
import com.docmind.presentation.theme.MutedInk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(documentId: Long, onBack: () -> Unit, viewModel: PdfDetailsViewModel = hiltViewModel()) {
    LaunchedEffect(documentId) { viewModel.bind(documentId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var mode by remember { mutableStateOf("quick") }
    val summary = state.document?.summary
    Scaffold(topBar = {
        TopAppBar(title = { Text("AI summary") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back") } })
    }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item { Text(state.document?.title ?: "Document", style = MaterialTheme.typography.headlineMedium) }
            item {
                androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("quick" to "Quick", "detailed" to "Detailed", "bullets" to "Bullets").forEach { (value, label) ->
                        if (mode == value) Button(onClick = { mode = value }) { Text(label) }
                        else androidx.compose.material3.OutlinedButton(onClick = { mode = value }) { Text(label) }
                    }
                }
            }
            if (summary == null && !state.isGenerating) {
                item {
                    Text("This document has not been summarized yet.", color = MutedInk)
                    Button(onClick = { viewModel.generateSummary(mode) }) { Text("Generate summary") }
                }
            } else if (state.isGenerating) {
                item { CircularProgressIndicator() }
            } else {
                item { Text(summary.orEmpty(), style = MaterialTheme.typography.bodyLarge) }
                item { Button(onClick = { viewModel.generateSummary(mode) }) { Text("Regenerate ${mode.replaceFirstChar { it.uppercase() }}") } }
                item {
                    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { clipboard.setText(AnnotatedString(summary.orEmpty())) }) { Icon(Icons.Outlined.ContentCopy, null); Text("Copy") }
                        Button(onClick = {
                            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, summary.orEmpty())
                            }, "Share summary"))
                        }) { Icon(Icons.Outlined.Share, null); Text("Share") }
                    }
                }
            }
            state.error?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.error) } }
        }
    }
}
