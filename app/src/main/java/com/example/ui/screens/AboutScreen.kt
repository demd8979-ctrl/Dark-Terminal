package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.AppConfigDefaults
import com.example.ui.MainUiState
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonTopBar
import com.example.ui.components.StaySecureBanner
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalDarkTerminalPalette

@Composable
fun AboutScreen(
    uiState: MainUiState,
    onOpenMenu: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenCyberSecurity: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val context = LocalContext.current
    val cfg = uiState.siteConfig

    var activePolicyDialog by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = "About",
            showBackButton = false,
            onLeadingClick = onOpenMenu,
            onThemeToggleClick = onToggleTheme,
            isDarkTheme = p.isDark
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Brand Banner Card
            item {
                NeonCard(isHighlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_dark_terminal_emblem),
                            contentDescription = "Dark Terminal mascot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = p.textPrimary,
                                            fontFamily = DisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = FontStyle.Italic
                                        )
                                    ) { append("DARK\n") }
                                    withStyle(
                                        SpanStyle(
                                            color = p.neonPrimary,
                                            fontFamily = DisplayFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = FontStyle.Italic
                                        )
                                    ) { append("TERMINAL") }
                                },
                                fontSize = 24.sp,
                                lineHeight = 26.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Learn • Code • Hack • Secure",
                                style = MaterialTheme.typography.labelMedium,
                                color = p.textSecondary
                            )
                        }
                    }
                }
            }

            // About This App card
            item {
                NeonCard {
                    Text(
                        text = "About This App",
                        style = MaterialTheme.typography.titleLarge,
                        color = p.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Dark Terminal is an educational learning platform for Termux, Linux administration, defensive cybersecurity, and authorized ethical testing concepts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = p.borderMuted)
                    Spacer(modifier = Modifier.height(10.dp))

                    AboutDetailRow(
                        icon = Icons.Filled.Verified,
                        label = "Version",
                        value = "${AppConfigDefaults.appVersionName} (Build ${AppConfigDefaults.appVersionCode})"
                    )
                    AboutDetailRow(
                        icon = Icons.Filled.Badge,
                        label = "Developer",
                        value = cfg.developerName.ifBlank { AppConfigDefaults.DEFAULT_DEVELOPER_NAME }
                    )
                    AboutDetailRow(
                        icon = Icons.Filled.Language,
                        label = "Website",
                        value = if (AppConfigDefaults.isValidHttpsUrl(cfg.websiteUrl)) cfg.websiteUrl else "Not configured",
                        clickable = AppConfigDefaults.isValidHttpsUrl(cfg.websiteUrl),
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(cfg.websiteUrl.trim())))
                            }.onFailure { onShowMessage("No browser available.") }
                        }
                    )
                    AboutDetailRow(
                        icon = Icons.Filled.Email,
                        label = "Contact",
                        value = if (AppConfigDefaults.isValidEmail(cfg.supportEmail)) cfg.supportEmail else "Not configured",
                        clickable = AppConfigDefaults.isValidEmail(cfg.supportEmail),
                        onClick = {
                            val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:${cfg.supportEmail.trim()}")
                                putExtra(Intent.EXTRA_SUBJECT, "Dark Terminal Support")
                            }
                            runCatching { context.startActivity(mailIntent) }
                                .onFailure { onShowMessage("No email app installed.") }
                        }
                    )
                }
            }

            // Legal, Privacy & Permissions
            item {
                NeonCard {
                    PolicyRow(
                        icon = Icons.Filled.PrivacyTip,
                        title = "Privacy Policy",
                        onClick = { activePolicyDialog = "privacy" },
                        testTag = "about_privacy_row"
                    )
                    HorizontalDivider(color = p.borderMuted)
                    PolicyRow(
                        icon = Icons.Filled.Gavel,
                        title = "Terms of Use & Ethical Scope",
                        onClick = { activePolicyDialog = "terms" }
                    )
                    HorizontalDivider(color = p.borderMuted)
                    PolicyRow(
                        icon = Icons.Filled.Code,
                        title = "Open Source Licenses",
                        onClick = { activePolicyDialog = "licenses" }
                    )
                    HorizontalDivider(color = p.borderMuted)
                    PolicyRow(
                        icon = Icons.Filled.Security,
                        title = "App Permissions Explained",
                        onClick = { activePolicyDialog = "permissions" }
                    )
                }
            }

            item {
                StaySecureBanner(
                    bannerText = cfg.safetyBannerText,
                    onClick = onOpenCyberSecurity
                )
            }
        }
    }

    activePolicyDialog?.let { key ->
        val (title, body) = when (key) {
            "privacy" -> "Privacy Policy" to """
                • On-Device Storage: Tutorial progress, bookmarks, notes, quiz scores, and admin catalog changes are stored locally in Room & DataStore on your device.
                • Analytics: Local engagement metrics are recorded only inside your device database and can be disabled or cleared anytime in Settings.
                • Network Requests: Internet is used strictly when you initiate a file download, sync a configured HTTPS catalog, or open an external documentation/community link.
                • No Ad SDKs: Dark Terminal contains no advertising trackers or hidden data harvesting.
            """.trimIndent()
            "terms" -> "Terms of Use & Ethical Scope" to """
                • Educational Purpose Only: All guides and tool references are provided strictly for defensive awareness, system administration, and authorized security testing.
                • Authorization Required: Never scan, probe, or test systems you do not own or lack explicit written permission to assess.
                • No Warranty: Verify commands in isolated local labs before running them in any environment.
            """.trimIndent()
            "licenses" -> "Open Source Notices" to """
                Dark Terminal is built with open-source libraries including:
                • AndroidX Jetpack Compose, Navigation, Room, DataStore, Lifecycle
                • Kotlin Coroutines & Flow
                • OkHttp & Moshi
                • Coil Image Loading
                • Google Fonts (Chakra Petch, Inter, JetBrains Mono)
            """.trimIndent()
            else -> "App Permissions" to """
                • INTERNET & ACCESS_NETWORK_STATE: Used for HTTPS resource downloads and opening user-requested documentation links.
                • POST_NOTIFICATIONS (Optional): Requested only if you enable learning/download alerts in Settings.
                • No Camera, Contacts, SMS, Location, Root, or Broad Storage permissions are requested.
            """.trimIndent()
        }
        AlertDialog(
            onDismissRequest = { activePolicyDialog = null },
            title = { Text(title) },
            text = { Text(body) },
            confirmButton = {
                TextButton(onClick = { activePolicyDialog = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun AboutDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    clickable: Boolean = false,
    onClick: () -> Unit = {}
) {
    val p = LocalDarkTerminalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (clickable) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = p.neonPrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelLarge,
            color = p.textSecondary,
            modifier = Modifier.width(88.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = if (clickable) p.neonPrimary else p.textPrimary
        )
    }
}

@Composable
private fun PolicyRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val p = LocalDarkTerminalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = p.neonPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = p.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = p.textMuted
        )
    }
}
