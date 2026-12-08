package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.LocalDarkTerminalPalette
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminAnalyticsTab(
    uiState: MainUiState,
    onClearAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val summary = uiState.analyticsSummary
    var confirmClear by remember { mutableStateOf(false) }
    val timeFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live Header
        item {
            NeonCard(isHighlighted = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(p.neonPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Real-Time Analytics",
                            style = MaterialTheme.typography.titleMedium,
                            color = p.textPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = p.neonPrimary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${summary.totalEvents} EVENTS",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.neonPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Live on-device engagement telemetry powered by Room reactive Flows.",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary
                )
            }
        }

        // KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(10.dp)) {
                        StatTile(Icons.Filled.Visibility, "${summary.totalScreenViews}", "Screen Views", Modifier.fillMaxWidth())
                    }
                    NeonCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(10.dp)) {
                        StatTile(Icons.Filled.MenuBook, "${summary.tutorialViewsCount}", "Tutorial Opens", Modifier.fillMaxWidth())
                    }
                    NeonCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(10.dp)) {
                        StatTile(Icons.Filled.DoneAll, "${summary.lessonCompletionsCount}", "Lessons Done", Modifier.fillMaxWidth())
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(10.dp)) {
                        StatTile(Icons.Filled.Build, "${summary.toolViewsCount}", "Tool Views", Modifier.fillMaxWidth())
                    }
                    NeonCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(10.dp)) {
                        StatTile(Icons.Filled.Quiz, "${summary.averageQuizPercent}%", "Avg Quiz", Modifier.fillMaxWidth())
                    }
                    NeonCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(10.dp)) {
                        StatTile(Icons.Filled.FileDownloadDone, "${summary.downloadsCompletedCount}", "Downloads", Modifier.fillMaxWidth())
                    }
                }
            }
        }

        // Custom Canvas Bar Chart
        item {
            NeonCard(isHighlighted = true) {
                Text(
                    text = "Activity Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.neonPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                val bars = summary.eventsByCategory
                val maxVal = (bars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val slotWidth = size.width / bars.size.coerceAtLeast(1)
                    val barWidth = (slotWidth * 0.48f).coerceAtMost(34.dp.toPx())
                    val maxBarHeight = size.height - 16.dp.toPx()

                    bars.forEachIndexed { idx, (_, value) ->
                        val ratio = value.toFloat() / maxVal.toFloat()
                        val h = (maxBarHeight * ratio).coerceAtLeast(if (value > 0) 8.dp.toPx() else 3.dp.toPx())
                        val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val y = size.height - h

                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(p.neonPrimary, p.cyanAccent.copy(alpha = 0.7f))
                            ),
                            topLeft = Offset(x, y),
                            size = Size(barWidth, h),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    bars.forEach { (label, count) ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$count", style = MaterialTheme.typography.labelSmall, color = p.neonPrimary, fontWeight = FontWeight.Bold)
                            Text(label, style = MaterialTheme.typography.labelSmall, color = p.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Top Tutorials & Top Tools
        if (summary.topTutorials.isNotEmpty() || summary.topTools.isNotEmpty()) {
            item {
                NeonCard {
                    if (summary.topTutorials.isNotEmpty()) {
                        Text("Most Viewed Tutorials", style = MaterialTheme.typography.titleSmall, color = p.neonPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        val topMax = summary.topTutorials.maxOf { it.second }.coerceAtLeast(1)
                        summary.topTutorials.forEach { (name, count) ->
                            RankingBarRow(name = name, count = count, max = topMax)
                        }
                    }
                    if (summary.topTools.isNotEmpty()) {
                        if (summary.topTutorials.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = p.borderMuted)
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        Text("Most Inspected Tools", style = MaterialTheme.typography.titleSmall, color = p.cyanAccent)
                        Spacer(modifier = Modifier.height(6.dp))
                        val toolMax = summary.topTools.maxOf { it.second }.coerceAtLeast(1)
                        summary.topTools.forEach { (name, count) ->
                            RankingBarRow(name = name, count = count, max = toolMax)
                        }
                    }
                }
            }
        }

        // Live Event Stream Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader("Live Event Stream", Icons.Filled.Timeline, modifier = Modifier.weight(1f))
                if (uiState.recentAnalytics.isNotEmpty()) {
                    TextButton(onClick = { confirmClear = true }) {
                        Text("Clear Log", color = CrimsonError)
                    }
                }
            }
        }

        if (uiState.recentAnalytics.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Analytics,
                    title = "No events recorded yet",
                    subtitle = "Navigate tutorials, tools, or downloads to see real-time telemetry populate here."
                )
            }
        } else {
            items(uiState.recentAnalytics.take(30), key = { it.id }) { ev ->
                NeonCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = timeFmt.format(Date(ev.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoFontFamily,
                            color = p.textMuted
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = p.neonPrimary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = ev.eventType,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ev.eventType == "ADMIN_UPDATE") AmberGold else p.neonPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = ev.targetLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear Analytics Log?") },
            text = { Text("This deletes all recorded local analytics events.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAnalytics()
                        confirmClear = false
                    }
                ) { Text("Clear", color = CrimsonError) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun RankingBarRow(name: String, count: Int, max: Int) {
    val p = LocalDarkTerminalPalette.current
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(name, style = MaterialTheme.typography.bodySmall, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text("$count", style = MaterialTheme.typography.labelSmall, color = p.neonPrimary)
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { (count.toFloat() / max.toFloat()).coerceIn(0f, 1f) },
            color = p.neonPrimary,
            trackColor = p.borderMuted,
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}
