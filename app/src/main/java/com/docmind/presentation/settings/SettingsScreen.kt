package com.docmind.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.docmind.data.settings.ThemeMode
import com.docmind.presentation.theme.MutedInk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val savedUrl by viewModel.backendUrl.collectAsStateWithLifecycle()
    var backendUrl by remember(savedUrl) { mutableStateOf(savedUrl) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(PaddingValues(horizontal = 20.dp, vertical = 24.dp)),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        Text("Shape DocMind around the way you work.", color = MutedInk, style = MaterialTheme.typography.bodyLarge)

        SettingSection(icon = Icons.Outlined.Palette, title = "Appearance") {
            Text("Theme", style = MaterialTheme.typography.titleMedium)
            ThemeMode.entries.forEach { option ->
                androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxWidth().clickable { viewModel.setTheme(option) }) {
                    RadioButton(selected = theme == option, onClick = { viewModel.setTheme(option) })
                    Text(option.name.lowercase().replaceFirstChar { it.uppercase() })
                }
            }
        }

        SettingSection(icon = Icons.Outlined.Cloud, title = "AI backend") {
            Text("DocMind sends document context only to the backend you configure. API keys stay server-side.", color = MutedInk, style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = backendUrl,
                onValueChange = { backendUrl = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Backend URL") },
                placeholder = { Text("https://your-server.example.com") }
            )
            Button(onClick = { viewModel.setBackendUrl(backendUrl) }) { Text("Save backend") }
        }

        SettingSection(icon = Icons.Outlined.Security, title = "Privacy") {
            Text("Imported PDFs are copied into DocMind's private app storage. The original files are never modified.", color = MutedInk, style = MaterialTheme.typography.bodyMedium)
        }

        SettingSection(icon = Icons.Outlined.Info, title = "About DocMind") {
            Text("Every PDF has a story. Let AI tell you.", style = MaterialTheme.typography.bodyMedium)
            Text("Version 1.0.0", color = MutedInk, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SettingSection(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, content: @Composable () -> Unit) {
    Surface(tonalElevation = 1.dp, shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
            HorizontalDivider()
            content()
        }
    }
}
