package com.docmind.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docmind.data.local.ChatMessageEntity
import com.docmind.data.remote.AiService
import com.docmind.domain.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: DocumentRepository,
    private val aiService: AiService
) : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
    val messages: StateFlow<List<ChatMessageEntity>> = _messages
    val isSending = MutableStateFlow(false)
    val error = MutableStateFlow<String?>(null)
    private var documentId: Long = 0

    fun bind(id: Long) {
        if (documentId == id) return
        documentId = id
        viewModelScope.launch { repository.observeChat(id).collect { _messages.value = it } }
    }

    fun ask(question: String) {
        if (question.isBlank() || isSending.value) return
        viewModelScope.launch {
            isSending.value = true
            error.value = null
            runCatching {
                val document = repository.observeDocument(documentId).first() ?: error("Document no longer exists.")
                val pages = repository.getPages(documentId)
                val terms = question.lowercase().split(Regex("\\W+")).filter { it.length > 2 }.toSet()
                val context = pages
                    .sortedByDescending { page -> terms.count { term -> page.extractedText.lowercase().contains(term) } }
                    .joinToString("\n\n") { "Page ${it.pageNumber}\n${it.extractedText}" }
                    .take(16_000)
                val response = aiService.ask(document.title, question, context)
                repository.saveChatMessage(ChatMessageEntity(documentId = documentId, message = question, response = response.answer, timestamp = System.currentTimeMillis()))
            }.onFailure { error.value = it.message ?: "Could not answer that question." }
            isSending.value = false
        }
    }
}
