package com.docmind.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.docmind.presentation.chat.ChatScreen
import com.docmind.presentation.home.HomeScreen
import com.docmind.presentation.pdfdetails.PdfDetailsScreen
import com.docmind.presentation.pdfviewer.PdfViewerScreen
import com.docmind.presentation.search.SearchScreen
import com.docmind.presentation.settings.SettingsScreen
import com.docmind.presentation.settings.SettingsViewModel
import com.docmind.presentation.summary.SummaryScreen

private object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val DETAILS = "details"
    const val SUMMARY = "summary"
    const val CHAT = "chat"
    const val VIEWER = "viewer"
}

@Composable
fun DocMindNavGraph(settingsViewModel: SettingsViewModel, navController: NavHostController = rememberNavController()) {
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.SEARCH, Routes.SETTINGS)

    Scaffold(bottomBar = {
        if (showBottomBar) {
            NavigationBar {
                Row(modifier = Modifier.fillMaxWidth()) {
                    BottomItem(navController, currentRoute, Routes.HOME, "Home", Icons.Outlined.Home, Modifier.weight(1f))
                    BottomItem(navController, currentRoute, Routes.SEARCH, "Search", Icons.Outlined.FolderOpen, Modifier.weight(1f))
                    BottomItem(navController, currentRoute, Routes.SETTINGS, "Settings", Icons.Outlined.Settings, Modifier.weight(1f))
                }
            }
        }
    }) { padding ->
        NavHost(navController, startDestination = Routes.HOME, modifier = Modifier.padding(padding)) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenDocument = { navController.navigate("${Routes.DETAILS}/$it") },
                    onOpenSearch = { navController.navigate(Routes.SEARCH) }
                )
            }
            composable(Routes.SEARCH) {
                SearchScreen(onBack = { navController.popBackStack() }, onOpenDocument = { navController.navigate("${Routes.DETAILS}/$it") })
            }
            composable(Routes.SETTINGS) { SettingsScreen(settingsViewModel) }
            composable("${Routes.DETAILS}/{documentId}", arguments = listOf(navArgument("documentId") { type = NavType.LongType })) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("documentId") ?: return@composable
                PdfDetailsScreen(
                    documentId = id,
                    onBack = { navController.popBackStack() },
                    onRead = { navController.navigate("${Routes.VIEWER}/$id") },
                    onSummary = { navController.navigate("${Routes.SUMMARY}/$id") },
                    onAsk = { navController.navigate("${Routes.CHAT}/$id") }
                )
            }
            composable("${Routes.SUMMARY}/{documentId}", arguments = listOf(navArgument("documentId") { type = NavType.LongType })) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("documentId") ?: return@composable
                SummaryScreen(id, onBack = { navController.popBackStack() })
            }
            composable("${Routes.CHAT}/{documentId}", arguments = listOf(navArgument("documentId") { type = NavType.LongType })) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("documentId") ?: return@composable
                ChatScreen(id, onBack = { navController.popBackStack() })
            }
            composable("${Routes.VIEWER}/{documentId}", arguments = listOf(navArgument("documentId") { type = NavType.LongType })) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("documentId") ?: return@composable
                PdfViewerScreen(id, onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
private fun BottomItem(navController: NavHostController, currentRoute: String?, route: String, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Column(
        modifier = modifier.clickable {
            navController.navigate(route) {
                popUpTo(Routes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (currentRoute == route) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (currentRoute == route) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
