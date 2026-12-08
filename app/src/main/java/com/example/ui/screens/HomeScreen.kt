package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ToolEntity
import com.example.data.local.TutorialEntity
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalDarkTerminalPalette

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onOpenMenu: () -> Unit,
    onOpenSearch: () -> Unit,
    onToggleTheme: () -> Unit,
    onGetStarted: () -> Unit,
    onViewAllTutorials: () -> Unit,
    onOpenTutorial: (TutorialEntity) -> Unit,
    onViewAllTools: () -> Unit,
    onOpenTool: (ToolEntity) -> Unit,
    onOpenCyberSecurity: () -> Unit,
    onOpenLinuxHandbook: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenCommunity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val featured = uiState.featuredTutorials

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = "Learn • Code • Hack • Secure",
            showBackButton = false,
            onLeadingClick = onOpenMenu,
            onSearchClick = onOpenSearch,
            onThemeToggleClick = onToggleTheme,
            isDarkTheme = p.isDark
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero Panel
            item {
                HeroBannerCard(
                    onGetStarted = onGetStarted
                )
            }

            // 2. Compact Honest Stats Row (derived directly from real database/tracked values)
            item {
                val completedLessons = uiState.lessonProgress.count { it.isCompleted }
                NeonCard(
                    modifier = Modifier.fillMaxWidth(),
                    isHighlighted = true,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatTile(
                            icon = Icons.Filled.Terminal,
                            value = "${uiState.tools.size}",
                            label = "Tools",
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(34.dp),
                            color = p.borderMuted
                        )
                        StatTile(
                            icon = Icons.Filled.PlayCircle,
                            value = "${uiState.tutorials.size}",
                            label = "Tutorials",
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(34.dp),
                            color = p.borderMuted
                        )
                        StatTile(
                            icon = Icons.Filled.CheckCircle,
                            value = "$completedLessons",
                            label = "Completed",
                            modifier = Modifier.weight(1f)
                        )
                        VerticalDivider(
                            modifier = Modifier.height(34.dp),
                            color = p.borderMuted
                        )
                        StatTile(
                            icon = Icons.Filled.Shield,
                            value = "${uiState.cyberTopics.size}",
                            label = "Modules",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Featured Tutorials Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Our Featured Tutorials",
                        icon = Icons.Filled.MenuBook,
                        actionLabel = "View All",
                        onActionClick = onViewAllTutorials
                    )

                    if (featured.isNotEmpty()) {
                        val pagerState = rememberPagerState(pageCount = { featured.size })
                        HorizontalPager(
                            state = pagerState,
                            pageSpacing = 12.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) { page ->
                            val tut = featured[page]
                            val views = uiState.tutorialViewCount(tut.id)
                            FeaturedTutorialCard(
                                tutorial = tut,
                                trackedViews = views,
                                onClick = { onOpenTutorial(tut) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(featured.size) { idx ->
                                val active = pagerState.currentPage == idx
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .height(6.dp)
                                        .width(if (active) 20.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(if (active) p.neonPrimary else p.borderMuted)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Popular Tools Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Popular Tools",
                        icon = Icons.Filled.Build,
                        actionLabel = "View All",
                        onActionClick = onViewAllTools
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(uiState.popularTools, key = { it.id }) { tool ->
                            NeonCard(
                                modifier = Modifier
                                    .width(88.dp)
                                    .testTag("popular_tool_${tool.id}"),
                                onClick = { onOpenTool(tool) },
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    ToolVectorBadge(iconKey = tool.iconKey, size = 40.dp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = tool.name.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. 2x2 Shortcut Cards Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShortcutTile(
                            icon = Icons.Filled.VerifiedUser,
                            title = "Cyber Security Resources",
                            subtitle = "Guides, Cheatsheets & More",
                            onClick = onOpenCyberSecurity,
                            testTag = "shortcut_cyber",
                            modifier = Modifier.weight(1f)
                        )
                        ShortcutTile(
                            icon = Icons.Filled.Terminal,
                            title = "Linux Commands Handbook",
                            subtitle = "Essential Commands",
                            onClick = onOpenLinuxHandbook,
                            testTag = "shortcut_linux",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShortcutTile(
                            icon = Icons.Filled.Download,
                            title = "Download Section",
                            subtitle = "Tools, Scripts & Resources",
                            onClick = onOpenDownloads,
                            testTag = "shortcut_downloads",
                            modifier = Modifier.weight(1f)
                        )
                        ShortcutTile(
                            icon = Icons.Filled.Groups,
                            title = "Join Our Community",
                            subtitle = "Let's Grow Together",
                            onClick = onOpenCommunity,
                            testTag = "shortcut_community",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 6. Stay Secure Bottom Banner
            item {
                StaySecureBanner(
                    bannerText = uiState.siteConfig.safetyBannerText,
                    onClick = onOpenCyberSecurity
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    onGetStarted: () -> Unit
) {
    val p = LocalDarkTerminalPalette.current
    NeonCard(
        modifier = Modifier.fillMaxWidth(),
        isHighlighted = true,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF030D07),
                            Color(0xFF061B0E),
                            Color(0xFF041109)
                        )
                    )
                )
        ) {
            // Right-side cyber hacker artwork
            Image(
                painter = painterResource(id = R.drawable.img_hero_hacker),
                contentDescription = "Ethical hacker terminal illustration",
                contentScale = ContentScale.Crop,
                alpha = 0.72f,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(0.58f)
                    .height(265.dp)
            )
            // Left gradient scrim so text stays crystal clear
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color(0xF2030A06),
                            0.55f to Color(0xD9030A06),
                            0.85f to Color(0x4D030A06),
                            1.0f to Color(0x22030A06)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Welcome to",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFE6FFF0)
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = Color.White,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic
                            )
                        ) {
                            append("DARK\n")
                        }
                        withStyle(
                            SpanStyle(
                                color = Color(0xFF00FF66),
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic
                            )
                        ) {
                            append("TERMINAL")
                        }
                    },
                    fontSize = 27.sp,
                    lineHeight = 29.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Termux & Linux Security Lab",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF00FF66)
                )
                Text(
                    text = "Authorized ethical learning only.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB7DEC6)
                )
                Spacer(modifier = Modifier.height(10.dp))

                val highlights = listOf(
                    "Learn Cyber Security",
                    "Explore Powerful Tools",
                    "Master Linux Commands",
                    "Hack Ethically & Securely"
                )
                highlights.forEach { item ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF00FF66),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF0FFF5),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                GlowButton(
                    text = "Get Started",
                    leadingIcon = Icons.Filled.RocketLaunch,
                    trailingIcon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    onClick = onGetStarted,
                    testTag = "hero_get_started_button"
                )
            }
        }
    }
}

@Composable
private fun FeaturedTutorialCard(
    tutorial: TutorialEntity,
    trackedViews: Int,
    onClick: () -> Unit
) {
    val p = LocalDarkTerminalPalette.current
    NeonCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("featured_tutorial_${tutorial.id}"),
        isHighlighted = true,
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TutorialArtworkBadge(
                artworkKey = tutorial.artworkKey,
                modifier = Modifier.size(width = 112.dp, height = 92.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tutorial.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tutorial.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = p.neonPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${tutorial.durationMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.textSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = null,
                            tint = p.neonPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (trackedViews > 0) "$trackedViews views" else tutorial.difficulty,
                            style = MaterialTheme.typography.labelSmall,
                            color = p.textSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(p.neonPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open ${tutorial.title}",
                    tint = Color(0xFF021609),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun ShortcutTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    NeonCard(
        modifier = modifier.testTag(testTag),
        onClick = onClick,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(p.neonPrimary.copy(alpha = 0.14f))
                    .border(1.dp, p.borderMuted, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = p.neonPrimary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = p.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = p.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
