package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.config.AppConfigDefaults
import com.example.ui.MainUiState
import com.example.ui.components.GlowButton
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonTopBar
import com.example.ui.components.StatTile
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LocalDarkTerminalPalette

@Composable
fun CommunityScreen(
    uiState: MainUiState,
    onOpenMenu: () -> Unit,
    onOpenAdminConfig: () -> Unit,
    onTrackCommunityClick: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val context = LocalContext.current
    val cfg = uiState.siteConfig

    val openExternalUrl: (String, String) -> Unit = { platform, url ->
        if (AppConfigDefaults.isValidHttpsUrl(url)) {
            onTrackCommunityClick(platform)
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())))
            }.onFailure {
                onShowMessage("No browser app available to open $platform link.")
            }
        } else {
            onShowMessage("$platform URL is not configured yet. Set it in Admin Panel.")
        }
    }

    val configuredCount = listOf(
        cfg.telegramUrl,
        cfg.discordUrl,
        cfg.youtubeUrl,
        cfg.facebookUrl
    ).count { AppConfigDefaults.isValidHttpsUrl(it) }

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = "Community",
            showBackButton = false,
            onLeadingClick = onOpenMenu
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                NeonCard(isHighlighted = true, contentPadding = PaddingValues(12.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_community_globe),
                        contentDescription = "Dark Terminal global community banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Join Our Community",
                        style = MaterialTheme.typography.headlineMedium,
                        color = p.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Connect, Learn and Grow Together",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 2x2 Community Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CommunityPlatformCard(
                            name = "Join Telegram",
                            subtitle = "Get latest updates",
                            icon = Icons.AutoMirrored.Filled.Send,
                            accent = Color(0xFF29B6F6),
                            configured = AppConfigDefaults.isValidHttpsUrl(cfg.telegramUrl),
                            onClick = { openExternalUrl("Telegram", cfg.telegramUrl) },
                            testTag = "community_telegram",
                            modifier = Modifier.weight(1f)
                        )
                        CommunityPlatformCard(
                            name = "Discord",
                            subtitle = "Chat with us",
                            icon = Icons.AutoMirrored.Filled.Chat,
                            accent = Color(0xFF7986CB),
                            configured = AppConfigDefaults.isValidHttpsUrl(cfg.discordUrl),
                            onClick = { openExternalUrl("Discord", cfg.discordUrl) },
                            testTag = "community_discord",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CommunityPlatformCard(
                            name = "YouTube",
                            subtitle = "Watch Tutorials",
                            icon = Icons.Filled.PlayCircle,
                            accent = Color(0xFFFF5252),
                            configured = AppConfigDefaults.isValidHttpsUrl(cfg.youtubeUrl),
                            onClick = { openExternalUrl("YouTube", cfg.youtubeUrl) },
                            testTag = "community_youtube",
                            modifier = Modifier.weight(1f)
                        )
                        CommunityPlatformCard(
                            name = "Facebook",
                            subtitle = "Follow Us",
                            icon = Icons.Filled.Public,
                            accent = Color(0xFF42A5F5),
                            configured = AppConfigDefaults.isValidHttpsUrl(cfg.facebookUrl),
                            onClick = { openExternalUrl("Facebook", cfg.facebookUrl) },
                            testTag = "community_facebook",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Honest Community Status Card (No fabricated 10K+ or 50K+ numbers!)
            item {
                NeonCard {
                    Text(
                        text = "Community Status",
                        style = MaterialTheme.typography.titleMedium,
                        color = p.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatTile(
                            icon = Icons.Filled.Link,
                            value = "$configuredCount / 4",
                            label = "Configured Links",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            icon = Icons.Filled.TouchApp,
                            value = "${uiState.recentAnalytics.count { it.eventType == "COMMUNITY_CLICK" }}",
                            label = "Visits Tracked",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            icon = Icons.Filled.CloudDone,
                            value = if (AppConfigDefaults.isValidHttpsUrl(cfg.remoteCatalogUrl)) "Synced" else "Local",
                            label = "Backend",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (configuredCount == 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "No external community URLs configured yet. Owners can add real HTTPS invite links in the Admin Panel.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                val primaryLanding = listOf(
                    cfg.communityLandingUrl,
                    cfg.telegramUrl,
                    cfg.discordUrl,
                    cfg.youtubeUrl,
                    cfg.facebookUrl
                ).firstOrNull { AppConfigDefaults.isValidHttpsUrl(it) }

                GlowButton(
                    text = if (primaryLanding != null) "Join Now" else "Configure Community Links",
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                    onClick = {
                        if (primaryLanding != null) {
                            openExternalUrl("Community", primaryLanding)
                        } else {
                            onOpenAdminConfig()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "community_join_now_btn"
                )
            }
        }
    }
}

@Composable
private fun CommunityPlatformCard(
    name: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    configured: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    NeonCard(
        modifier = modifier.testTag(testTag),
        isHighlighted = configured,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = name, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                color = p.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (configured) subtitle else "Not configured yet",
                style = MaterialTheme.typography.labelSmall,
                color = if (configured) ElectricCyan else p.textMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
