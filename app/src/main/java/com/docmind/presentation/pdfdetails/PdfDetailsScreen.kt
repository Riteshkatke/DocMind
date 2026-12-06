package com.docmind.presentation.pdfdetails

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.docmind.presentation.common.MetricPill
import com.docmind.presentation.common.StatusBadge
import com.docmind.presentation.common.formatBytes
import com.docmind.presentation.common.formatDate
import com.docmind.presentation.theme.MutedInk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfDetailsScreen(
    documentId: Long,
    onBack: () -> Unit,
    onRead: () -> Unit,
    onSummary: () -> Unit,
    onAsk: () -> Unit,
    viewModel: PdfDetailsViewModel = hiltViewModel()
) {
    LaunchedEffect(documentId) { viewModel.bind(documentId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val document = state.document
    val context = LocalContext.current
    var showDelete by remember { mutableStateOf(false) }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Document details") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") } },
            actions = { IconButton(onClick = { showDelete = true }) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete") } }
        )
    }) { padding ->
        if (document == null) {
            Column(Modifier.fillMaxSize().padding(padding), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(document.title, style = MaterialTheme.typography.headlineMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(6.dp))
                            Text(document.originalFileName, color = MutedInk, style = MaterialTheme.typography.bodyMedium)
                        }
                        StatusBadge(document.summaryStatus)
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricPill(Icons.Outlined.MenuBook, "${document.pageCount} pages")
                        MetricPill(Icons.Outlined.IosShare, formatBytes(document.fileSize))
                    }
                    Text("Imported ${formatDate(document.dateAdded)}", color = MutedInk, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onRead, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.MenuBook, null, Modifier.size(18.dp)); Spacer(Modifier.size(6.dp)); Text("Read") }
                        OutlinedButton(onClick = onAsk, modifier = Modifier.weight(1f)) { Icon(Icons.Outlined.QuestionAnswer, null, Modifier.size(18.dp)); Spacer(Modifier.size(6.dp)); Text("Ask AI") }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.size(8.dp))
                            Text("AI summary", style = MaterialTheme.typography.titleLarge)
                        }
                        Text(document.description ?: "Generate a summary to see what this document is about.", color = MutedInk, style = MaterialTheme.typography.bodyLarge)
                        if (document.summary != null) {
                            Text(document.summary, style = MaterialTheme.typography.bodyMedium)
                        }
                        document.keywords?.takeIf { it.isNotBlank() }?.let { Text("Keywords · $it", color = MutedInk, style = MaterialTheme.typography.bodySmall) }
                        if (state.error != null) Text(state.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        if (state.isGenerating) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text("Reading your document…", color = MutedInk)
                            }
                        } else {
                            Button(onClick = { viewModel.generateSummary() }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(18.dp)); Spacer(Modifier.size(8.dp)); Text(if (document.summary == null) "Generate summary" else "Refresh summary")
                            }
                        }
                        if (document.summary != null) {
                            OutlinedButton(onClick = onSummary, modifier = Modifier.fillMaxWidth()) { Text("Open full summary") }
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = {
                            val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", java.io.File(document.localFilePath))
                            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }, "Share PDF"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Icon(Icons.Outlined.IosShare, null, Modifier.size(18.dp)); Spacer(Modifier.size(8.dp)); Text("Share PDF") }
                }
            }
        }
    }

    if (showDelete && document != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete document?") },
            text = { Text("This removes the saved copy and its summaries from DocMind.") },
            confirmButton = { TextButton(onClick = { showDelete = false; viewModel.delete(onBack) }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancel") } }
        )
    }
}
