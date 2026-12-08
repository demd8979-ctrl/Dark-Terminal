package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.config.AppConfigDefaults
import com.example.data.local.ToolEntity
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.AmberGold
import com.example.ui.theme.LocalDarkTerminalPalette

@Composable
fun ToolsHubScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onSelectFilter: (String) -> Unit,
    onSelectTool: (ToolEntity) -> Unit,
    onOpenToolDetail: (ToolEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val filters = listOf("All", "Scanning", "Exploitation", "Wireless")
    val selectedTool = uiState.activeSelectedTool

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = "Powerful Tools",
            showBackButton = true,
            onLeadingClick = onBack,
            onSearchClick = onOpenSearch
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { cat ->
                    CategoryChip(
                        label = cat,
                        selected = uiState.toolCategoryFilter == cat,
                        onClick = { onSelectFilter(cat) },
                        testTag = "tool_filter_$cat"
                    )
                }
            }

            if (uiState.filteredTools.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.Build,
                    title = "No tools in ${uiState.toolCategoryFilter}",
                    subtitle = "Choose another category or add tools in the Admin Panel.",
                    actionLabel = "Show All",
                    onAction = { onSelectFilter("All") }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 104.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.filteredTools, key = { it.id }) { tool ->
                        val isSelected = selectedTool?.id == tool.id
                        NeonCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(114.dp)
                                .testTag("tool_tile_${tool.id}"),
                            isHighlighted = isSelected,
                            cornerRadius = 14.dp,
                            onClick = { onSelectTool(tool) },
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                ToolVectorBadge(iconKey = tool.iconKey, size = 46.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = tool.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) p.neonPrimary else p.textPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Dynamic bottom Tool Information panel matching screenshot
            if (selectedTool != null) {
                NeonCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 94.dp),
                    isHighlighted = true,
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AddCircle,
                            contentDescription = null,
                            tint = p.neonPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tool Information",
                            style = MaterialTheme.typography.titleMedium,
                            color = p.neonPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = selectedTool.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = p.textPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = selectedTool.shortDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedTool.category,
                            style = MaterialTheme.typography.labelMedium,
                            color = p.cyanAccent
                        )
                        GlowButton(
                            text = "Open Tool",
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { onOpenToolDetail(selectedTool) },
                            testTag = "open_selected_tool_btn"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ToolDetailScreen(
    tool: ToolEntity?,
    uiState: MainUiState,
    onBack: () -> Unit,
    onToggleBookmark: (ToolEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val context = LocalContext.current

    if (tool == null) {
        Column(modifier = modifier.fillMaxSize()) {
            NeonTopBar(subtitle = "Tool Details", showBackButton = true, onLeadingClick = onBack)
            Box(modifier = Modifier.padding(16.dp)) {
                ErrorState("Tool not found.", onRetry = onBack)
            }
        }
        return
    }

    val isBookmarked = uiState.bookmarks.any { it.targetType == "TOOL" && it.targetId == tool.id }

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = tool.name,
            showBackButton = true,
            onLeadingClick = onBack,
            extraActionIcon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            extraActionDesc = if (isBookmarked) "Remove bookmark" else "Bookmark tool",
            onExtraActionClick = { onToggleBookmark(tool) }
        )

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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ToolVectorBadge(iconKey = tool.iconKey, size = 56.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tool.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = p.textPrimary
                            )
                            Text(
                                text = "Category: ${tool.category}",
                                style = MaterialTheme.typography.labelMedium,
                                color = p.neonPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = tool.shortDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )
                }
            }

            item { DetailSectionCard(Icons.Filled.Info, "Purpose & Capabilities", tool.purpose) }
            item { DetailSectionCard(Icons.Filled.VerifiedUser, "Safe & Authorized Lab Use", tool.authorizedUse) }
            item { DetailSectionCard(Icons.Filled.Computer, "Supported Platforms", tool.supportedPlatforms) }
            item { DetailSectionCard(Icons.Filled.Checklist, "Prerequisites", tool.prerequisites) }

            item {
                NeonCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AmberGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Android Compatibility & Limitations", style = MaterialTheme.typography.titleMedium, color = AmberGold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tool.androidLimitations,
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textPrimary
                    )
                }
            }

            if (AppConfigDefaults.isValidHttpsUrl(tool.officialDocsUrl)) {
                item {
                    GlowButton(
                        text = "Open Official Documentation",
                        leadingIcon = Icons.Filled.OpenInBrowser,
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(tool.officialDocsUrl))
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "open_tool_docs_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    val p = LocalDarkTerminalPalette.current
    NeonCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = p.neonPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = p.neonPrimary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
    }
}
