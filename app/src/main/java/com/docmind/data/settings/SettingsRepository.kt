package com.docmind.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.docMindDataStore by preferencesDataStore(name = "docmind_settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class SettingsRepository @Inject constructor(@ApplicationContext private val context: Context) {
    private object Keys {
        val theme = stringPreferencesKey("theme")
        val backendUrl = stringPreferencesKey("backend_url")
    }

    val theme: Flow<ThemeMode> = context.docMindDataStore.data.map {
        runCatching { ThemeMode.valueOf(it[Keys.theme] ?: ThemeMode.SYSTEM.name) }.getOrDefault(ThemeMode.SYSTEM)
    }
    val backendUrl: Flow<String> = context.docMindDataStore.data.map { it[Keys.backendUrl] ?: "" }

    suspend fun setTheme(mode: ThemeMode) {
        context.docMindDataStore.edit { it[Keys.theme] = mode.name }
    }

    suspend fun setBackendUrl(url: String) {
        context.docMindDataStore.edit { it[Keys.backendUrl] = url.trim() }
    }
}
