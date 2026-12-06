package com.docmind.presentation.pdfdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docmind.data.local.DocumentEntity
import com.docmind.data.local.SummaryStatus
import com.docmind.data.remote.AiService
import com.docmind.domain.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailsUiState(val document: DocumentEntity? = null, val isGenerating: Boolean = false, val error: String? = null)

@HiltViewModel
class PdfDetailsViewModel @Inject constructor(
    private val repository: DocumentRepository,
    private val aiService: AiService
) : ViewModel() {
    private var documentId: Long = 0
    private val generating = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)
    private val _state = MutableStateFlow(DetailsUiState())
    val state: StateFlow<DetailsUiState> = _state
    private var observeJob: kotlinx.coroutines.Job? = null

    fun bind(id: Long) {
        if (documentId == id && observeJob?.isActive == true) return
        documentId = id
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            combine(repository.observeDocument(id), generating, error) { doc, busy, message ->
            DetailsUiState(doc, busy, message)
            }.collect { _state.value = it }
        }
        viewModelScope.launch { repository.markOpened(id) }
    }

    fun generateSummary(mode: String = "detailed") {
        viewModelScope.launch {
            val document = state.value.document ?: return@launch
            generating.value = true
            error.value = null
            repository.updateSummary(documentId, document.summary, document.description, document.keywords, SummaryStatus.PROCESSING.name)
            runCatching {
                val pages = repository.getPages(documentId)
                val content = pages.joinToString("\n\n") { "Page ${it.pageNumber}\n${it.extractedText}" }.take(30_000)
                if (content.isBlank()) error("No selectable text was found in this PDF.")
                val response = aiService.summarize(document.title, content, mode)
                val formatted = buildString {
                    response.summary?.takeIf { it.isNotBlank() }?.let { append(it) }
                    if (response.mainTopics.isNotEmpty()) append("\n\nMain topics\n").append(response.mainTopics.joinToString("\n") { "• $it" })
                    if (response.importantPoints.isNotEmpty()) append("\n\nImportant points\n").append(response.importantPoints.joinToString("\n") { "• $it" })
                    if (response.keyTakeaways.isNotEmpty()) append("\n\nKey takeaways\n").append(response.keyTakeaways.joinToString("\n") { "• $it" })
                }
                repository.updateSummary(documentId, formatted.ifBlank { response.summary }, response.description, response.keywords.joinToString(", "), SummaryStatus.READY.name)
            }.onFailure {
                error.value = it.message ?: "Could not generate a summary."
                repository.updateSummary(documentId, document.summary, document.description, document.keywords, SummaryStatus.FAILED.name)
            }
            generating.value = false
        }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            state.value.document?.let { repository.deleteDocument(it); onDeleted() }
        }
    }
}
