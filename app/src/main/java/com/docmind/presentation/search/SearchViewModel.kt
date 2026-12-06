package com.docmind.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docmind.domain.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(repository: DocumentRepository) : ViewModel() {
    val query = MutableStateFlow("")
    val results = query.flatMapLatest(repository::searchDocuments)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
