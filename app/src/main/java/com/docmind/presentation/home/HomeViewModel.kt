package com.docmind.presentation.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docmind.data.local.DocumentEntity
import com.docmind.domain.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val documents: List<DocumentEntity> = emptyList(),
    val isImporting: Boolean = false,
    val importProgress: Int = 0,
    val importTotal: Int = 0,
    val message: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: DocumentRepository) : ViewModel() {
    private val importState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = combine(repository.observeDocuments(), importState) { documents, status ->
        status.copy(documents = documents)
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun importDocuments(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            importState.value = HomeUiState(isImporting = true, importProgress = 0, importTotal = uris.size)
            repository.importDocuments(uris) { completed, total ->
                importState.value = importState.value.copy(importProgress = completed, importTotal = total)
            }.let { report ->
                val message = buildString {
                    if (report.imported.isNotEmpty()) append("Imported ${report.imported.size} PDF")
                    if (report.duplicates.isNotEmpty()) append(if (isNotEmpty()) " · " else "").append("${report.duplicates.size} duplicate")
                    if (report.failures.isNotEmpty()) append(if (isNotEmpty()) " · " else "").append("${report.failures.size} failed")
                }
                importState.value = HomeUiState(message = message.ifBlank { "Nothing imported" })
            }
        }
    }

    fun clearMessage() {
        importState.value = importState.value.copy(message = null)
    }
}
