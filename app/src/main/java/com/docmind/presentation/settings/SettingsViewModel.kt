package com.docmind.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.docmind.data.settings.SettingsRepository
import com.docmind.data.settings.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(private val repository: SettingsRepository) : ViewModel() {
    val theme: StateFlow<ThemeMode> = repository.theme.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)
    val backendUrl: StateFlow<String> = repository.backendUrl.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    fun setTheme(mode: ThemeMode) = viewModelScope.launch { repository.setTheme(mode) }
    fun setBackendUrl(url: String) = viewModelScope.launch { repository.setBackendUrl(url) }
}
