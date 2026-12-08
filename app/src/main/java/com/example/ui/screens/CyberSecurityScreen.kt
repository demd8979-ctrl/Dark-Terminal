package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CyberTopicEntity
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.AmberGold
import com.example.ui.theme.LocalDarkTerminalPalette

@Composable
fun CyberSecurityScreen(
    uiState: MainUiState,
    onOpenMenu: () -> Unit,
    onOpenTopic: (CyberTopicEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val tips = remember {
        listOf(
            "Always use strong unique passphrases and enable phishing-resistant MFA.",
            "Keep your OS, browser, and Termux packages patched against known CVEs.",
            "Verify SHA-256 checksums before trusting downloaded tools or archives.",
            "Never perform security scans without explicit written authorization."
        )
    }
    var tipIndex by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = "Cyber Security",
            showBackButton = false,
            onLeadingClick = onOpenMenu
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                NeonCard(isHighlighted = true, contentPadding = PaddingValues(14.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_cyber_shield),
                        contentDescription = "Cyber security shield illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Cyber Security",
                        style = MaterialTheme.typography.headlineMedium,
                        color = p.textPrimary
                    )
                    Text(
                        text = "Protect Yourself in the Digital World",
                        style = MaterialTheme.typography.titleSmall,
                        color = p.neonPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Learn defensive essentials, privacy hygiene, and ethical security testing concepts—strictly for authorized systems you own or have written permission to test.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary
                    )
                }
            }

            items(uiState.cyberTopics, key = { it.id }) { topic ->
                NeonCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cyber_topic_${topic.id}"),
                    onClick = { onOpenTopic(topic) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(p.neonPrimary.copy(alpha = 0.14f))
                                .border(1.dp, p.borderMuted, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = topicIcon(topic.iconKey),
                                contentDescription = null,
                                tint = p.neonPrimary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = p.textPrimary
                            )
                            Text(
                                text = topic.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = p.textSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open ${topic.title}",
                            tint = p.neonPrimary
                        )
                    }
                }
            }

            item {
                NeonCard(
                    isHighlighted = true,
                    onClick = { tipIndex = (tipIndex + 1) % tips.size },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "Security Tip",
                            tint = AmberGold,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Security Tip (tap for next):",
                                style = MaterialTheme.typography.titleSmall,
                                color = AmberGold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tips[tipIndex],
                                style = MaterialTheme.typography.bodySmall,
                                color = p.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CyberTopicDetailScreen(
    topic: CyberTopicEntity?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    if (topic == null) {
        Column(modifier = modifier.fillMaxSize()) {
            NeonTopBar(subtitle = "Cyber Security", showBackButton = true, onLeadingClick = onBack)
            Box(modifier = Modifier.padding(16.dp)) {
                ErrorState("Module not found.", onRetry = onBack)
            }
        }
        return
    }

    val checklist = topic.defensiveChecklistPipe.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    val checkedItems = remember(topic.id) { mutableStateMapOf<Int, Boolean>() }

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(subtitle = topic.title, showBackButton = true, onLeadingClick = onBack)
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
                    Text(topic.title, style = MaterialTheme.typography.headlineSmall, color = p.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(topic.summary, style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
                }
            }

            item {
                NeonCard {
                    Text(
                        text = "Defensive Hardening Checklist",
                        style = MaterialTheme.typography.titleMedium,
                        color = p.neonPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    checklist.forEachIndexed { idx, line ->
                        val checked = checkedItems[idx] == true
                        NeonCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            isHighlighted = checked,
                            onClick = { checkedItems[idx] = !checked },
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (checked) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                    contentDescription = null,
                                    tint = if (checked) p.neonPrimary else p.textMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = p.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            item {
                NeonCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Science, contentDescription = null, tint = p.cyanAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Authorized Lab Exercise", style = MaterialTheme.typography.titleMedium, color = p.cyanAccent)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(topic.labGuidance, style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
                }
            }
        }
    }
}

private fun topicIcon(key: String): ImageVector = when (key) {
    "shield_check" -> Icons.Filled.VerifiedUser
    "network" -> Icons.Filled.Hub
    "web" -> Icons.Filled.Language
    "pentest" -> Icons.Filled.Security
    "forensics" -> Icons.Filled.ManageSearch
    else -> Icons.Filled.Shield
}
