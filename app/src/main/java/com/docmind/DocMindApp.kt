package com.docmind

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.docmind.navigation.DocMindNavGraph
import com.docmind.presentation.settings.SettingsViewModel
import com.docmind.presentation.splash.SplashScreen
import com.docmind.presentation.theme.DocMindTheme
import kotlinx.coroutines.delay

@Composable
fun DocMindApp(settingsViewModel: SettingsViewModel = hiltViewModel()) {
    val theme by settingsViewModel.theme.collectAsStateWithLifecycle()
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1_050)
        showSplash = false
    }
    DocMindTheme(themeMode = theme) {
        if (showSplash) SplashScreen() else DocMindNavGraph(settingsViewModel)
    }
}
