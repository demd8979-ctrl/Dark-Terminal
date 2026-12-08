package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.LocalDarkTerminalPalette

@Composable
fun SearchScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onOpenTutorial: (TutorialEntity) -> Unit,
    onOpenTool: (ToolEntity) -> Unit,
    onOpenTopic: (CyberTopicEntity) -> Unit,
    onOpenDownloads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val results = uiState.searchResults

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(subtitle = "Search Offline & Catalog", showBackButton = true, onLeadingClick = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 14.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                placeholder = { Text("Search tutorials, tools, Linux commands...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = p.neonPrimary) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = onClearQuery, modifier = Modifier.testTag("search_clear_btn")) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.debouncedQuery.isBlank()) {
                EmptyState(
                    icon = Icons.Filled.SavedSearch,
                    title = "Search All Local Content",
                    subtitle = "Works offline across all tutorials, lessons, tools, cybersecurity guides, and downloadable resources."
                )
            } else if (results.isEmpty) {
                EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = "No results for \"${uiState.debouncedQuery}\"",
                    subtitle = "Try keywords like Termux, Nmap, Wireshark, Linux, or OWASP.",
                    actionLabel = "Clear Search",
                    onAction = onClearQuery
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (results.tutorials.isNotEmpty()) {
                        item { SectionHeader("Tutorials (${results.tutorials.size})", Icons.Filled.MenuBook) }
                        items(results.tutorials, key = { "t_${it.id}" }) { tut ->
                            NeonCard(onClick = { onOpenTutorial(tut) }) {
                                Text(tut.title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                                Text(tut.description, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                            }
                        }
                    }
                    if (results.lessons.isNotEmpty()) {
                        item { SectionHeader("Lessons (${results.lessons.size})", Icons.Filled.Article) }
                        items(results.lessons, key = { "l_${it.id}" }) { lesson ->
                            val parent = uiState.tutorials.firstOrNull { it.id == lesson.tutorialId }
                            NeonCard(onClick = { parent?.let(onOpenTutorial) }) {
                                Text(lesson.title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                                if (parent != null) {
                                    Text("In ${parent.title}", style = MaterialTheme.typography.labelSmall, color = p.neonPrimary)
                                }
                            }
                        }
                    }
                    if (results.tools.isNotEmpty()) {
                        item { SectionHeader("Tools (${results.tools.size})", Icons.Filled.Build) }
                        items(results.tools, key = { "tool_${it.id}" }) { tool ->
                            NeonCard(onClick = { onOpenTool(tool) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ToolVectorBadge(iconKey = tool.iconKey, size = 34.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(tool.name, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                                        Text(tool.shortDescription, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                    if (results.cyberTopics.isNotEmpty()) {
                        item { SectionHeader("Cyber Security (${results.cyberTopics.size})", Icons.Filled.Shield) }
                        items(results.cyberTopics, key = { "c_${it.id}" }) { topic ->
                            NeonCard(onClick = { onOpenTopic(topic) }) {
                                Text(topic.title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                                Text(topic.subtitle, style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                            }
                        }
                    }
                    if (results.resources.isNotEmpty()) {
                        item { SectionHeader("Resources (${results.resources.size})", Icons.Filled.Download) }
                        items(results.resources, key = { "r_${it.id}" }) { res ->
                            NeonCard(onClick = onOpenDownloads) {
                                Text(res.title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                                Text(res.fileName, style = MaterialTheme.typography.labelSmall, color = p.neonPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetAnalytics: (Boolean) -> Unit,
    onSetTtsRate: (Float) -> Unit,
    onClearLearningHistory: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    var confirmResetHistory by remember { mutableStateOf(false) }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetNotifications(true)
            onShowMessage("Download & learning alerts enabled.")
        } else {
            onSetNotifications(false)
            onShowMessage("Notification permission denied.")
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(subtitle = "Settings", showBackButton = true, onLeadingClick = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NeonCard(isHighlighted = true) {
                    Text("Appearance & Theme", style = MaterialTheme.typography.titleMedium, color = p.neonPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    AppThemeMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.settings.themeMode == mode,
                                onClick = { onSelectTheme(mode) },
                                modifier = Modifier.testTag("theme_radio_${mode.name}")
                            )
                            Text(mode.label, style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
                        }
                    }
                }
            }

            item {
                NeonCard {
                    Text("Preferences & Privacy", style = MaterialTheme.typography.titleMedium, color = p.neonPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Download & Study Notifications", style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
                            Text("Opt-in alerts for completed downloads.", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                        }
                        Switch(
                            checked = uiState.settings.notificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSetNotifications(enable)
                                }
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Local Session Analytics", style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
                            Text("Feeds your on-device Real-Time Analytics Dashboard.", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                        }
                        Switch(
                            checked = uiState.settings.analyticsEnabled,
                            onCheckedChange = onSetAnalytics
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Text-to-Speech Rate: ${String.format("%.1fx", uiState.settings.ttsSpeechRate)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textPrimary
                    )
                    Slider(
                        value = uiState.settings.ttsSpeechRate,
                        onValueChange = onSetTtsRate,
                        valueRange = 0.6f..1.6f
                    )
                }
            }

            item {
                NeonCard {
                    Text("Admin & Storage", style = MaterialTheme.typography.titleMedium, color = p.neonPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    GlowButton(
                        text = "Open Admin Panel & Analytics",
                        leadingIcon = Icons.Filled.AdminPanelSettings,
                        onClick = onOpenAdminPanel,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "settings_open_admin_btn"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GlowButton(
                        text = "Clear Learning Progress, Notes & Bookmarks",
                        leadingIcon = Icons.Filled.DeleteForever,
                        outlined = true,
                        onClick = { confirmResetHistory = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (confirmResetHistory) {
        AlertDialog(
            onDismissRequest = { confirmResetHistory = false },
            title = { Text("Clear Learning History?") },
            text = { Text("This clears lesson completion, bookmarks, saved notes, and quiz attempts. Tutorials and tools remain intact.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearLearningHistory()
                        confirmResetHistory = false
                    }
                ) { Text("Clear", color = CrimsonError) }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetHistory = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun HelpScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(subtitle = "Help & Ethical Lab Guide", showBackButton = true, onLeadingClick = onBack)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NeonCard(isHighlighted = true) {
                    Text("How to Practice Safely", style = MaterialTheme.typography.titleLarge, color = p.neonPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "1. Use isolated local environments (Termux userland, localhost 127.0.0.1, Docker, or local VMs).\n" +
                            "2. Never run scanning or auditing utilities against external websites or public IPs without written permission.\n" +
                            "3. Non-rooted Android restricts raw Wi-Fi monitor mode and raw SYN sockets—Tool Details clearly mark desktop-only workflows.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textPrimary
                    )
                }
            }
            item {
                NeonCard {
                    Text("Offline-First Guarantee", style = MaterialTheme.typography.titleMedium, color = p.neonPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "All starter tutorials, lessons, tool guides, cybersecurity modules, notes, bookmarks, and search work 100% offline. Internet is only needed when downloading catalog files or opening external docs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )
                }
            }
        }
    }
}
