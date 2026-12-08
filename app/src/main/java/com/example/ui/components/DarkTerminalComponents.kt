package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@Composable
fun DarkTerminalBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalDarkTerminalPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(p.bg)
            .drawBehind {
                // Subtle cyber radial glow + subtle circuit grid lines
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            p.neonPrimary.copy(alpha = if (p.isDark) 0.10f else 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.14f),
                        radius = size.width * 0.9f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            p.neonPrimary.copy(alpha = if (p.isDark) 0.07f else 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.15f, size.height * 0.85f),
                        radius = size.width * 0.7f
                    )
                )
                val gridColor = p.neonPrimary.copy(alpha = if (p.isDark) 0.045f else 0.03f)
                val step = 48.dp.toPx()
                var x = step
                while (x < size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
            },
        content = content
    )
}

@Composable
fun NeonCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val p = LocalDarkTerminalPalette.current
    Box(
        modifier = modifier
            .size(44.dp)
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(CircleShape)
            .background(p.cardSurface)
            .border(1.2.dp, p.borderBright.copy(alpha = 0.75f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = p.neonPrimary,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun NeonTopBar(
    subtitle: String,
    showBackButton: Boolean = false,
    onLeadingClick: () -> Unit,
    onSearchClick: (() -> Unit)? = null,
    onThemeToggleClick: (() -> Unit)? = null,
    isDarkTheme: Boolean = true,
    extraActionIcon: ImageVector? = null,
    extraActionDesc: String? = null,
    onExtraActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NeonCircleIconButton(
            icon = if (showBackButton) Icons.AutoMirrored.Filled.ArrowBack else Icons.Filled.Menu,
            contentDescription = if (showBackButton) "Navigate back" else "Open navigation menu",
            onClick = onLeadingClick,
            testTag = if (showBackButton) "top_back_button" else "top_menu_button"
        )

        Spacer(modifier = Modifier.width(10.dp))

        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_dark_terminal_emblem),
                contentDescription = "Dark Terminal mascot emblem",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .border(1.2.dp, p.neonPrimary.copy(alpha = 0.85f), CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(8.dp))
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
                        ) {
                            append("DARK ")
                        }
                        withStyle(
                            SpanStyle(
                                color = p.neonPrimary,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic
                            )
                        ) {
                            append("TERMINAL")
                        }
                    },
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = p.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (extraActionIcon != null && onExtraActionClick != null) {
            NeonCircleIconButton(
                icon = extraActionIcon,
                contentDescription = extraActionDesc ?: "Action",
                onClick = onExtraActionClick,
                testTag = "top_extra_button"
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (onSearchClick != null) {
            NeonCircleIconButton(
                icon = Icons.Filled.Search,
                contentDescription = "Search tutorials, tools, and resources",
                onClick = onSearchClick,
                testTag = "top_search_button"
            )
        }

        if (onThemeToggleClick != null) {
            Spacer(modifier = Modifier.width(8.dp))
            NeonCircleIconButton(
                icon = if (isDarkTheme) Icons.Filled.NightsStay else Icons.Filled.LightMode,
                contentDescription = "Switch app theme",
                onClick = onThemeToggleClick,
                testTag = "top_theme_button"
            )
        }
    }
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val p = LocalDarkTerminalPalette.current
    val borderColor by animateColorAsState(
        targetValue = if (isHighlighted) p.borderBright else p.borderMuted,
        animationSpec = tween(220),
        label = "neonBorder"
    )
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .then(
                if (isHighlighted && p.isDark) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = p.neonPrimary,
                        spotColor = p.neonPrimary
                    )
                } else Modifier
            )
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = if (isHighlighted) p.cardElevated else p.cardSurface,
        border = BorderStroke(if (isHighlighted) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    outlined: Boolean = false,
    testTag: String? = null
) {
    val p = LocalDarkTerminalPalette.current
    val shape = RoundedCornerShape(50)
    val baseModifier = modifier
        .heightIn(min = 48.dp)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
        .clip(shape)
        .then(
            if (outlined) {
                Modifier
                    .background(p.cardSurface)
                    .border(1.3.dp, if (enabled) p.borderBright else p.borderMuted, shape)
            } else {
                Modifier
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = if (enabled) {
                                listOf(Color(0xFF009944), p.neonPrimary, Color(0xFF00C853))
                            } else {
                                listOf(Color(0xFF1F3828), Color(0xFF24422E))
                            }
                        )
                    )
                    .border(1.dp, p.neonSecondary.copy(alpha = if (enabled) 0.9f else 0.3f), shape)
            }
        )
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 20.dp, vertical = 10.dp)

    Row(
        modifier = baseModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        val contentColor = when {
            !enabled -> p.textMuted
            outlined -> p.textPrimary
            p.isDark -> Color(0xFF021609)
            else -> Color.White
        }
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (outlined) p.neonPrimary else contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = if (outlined) p.neonPrimary else contentColor,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val p = LocalDarkTerminalPalette.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .heightIn(min = 38.dp)
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(shape)
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(Color(0xFF00C853), p.neonPrimary))
                } else {
                    Brush.horizontalGradient(listOf(p.cardSurface, p.cardSurface))
                }
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) p.neonSecondary else p.borderMuted,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) (if (p.isDark) Color(0xFF021609) else Color.White) else p.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    icon: ImageVector,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = p.neonPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = p.textPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (actionLabel != null && onActionClick != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = p.neonPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = p.neonPrimary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun StatTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    Column(
        modifier = modifier.padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = p.neonPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = p.textPrimary,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = p.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ToolVectorBadge(
    iconKey: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val p = LocalDarkTerminalPalette.current
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        when (iconKey.lowercase()) {
            "metasploit" -> {
                Canvas(modifier = Modifier.fillMaxSize(0.84f)) {
                    val w = this.size.width
                    val h = this.size.height
                    val shield = Path().apply {
                        moveTo(w * 0.5f, 0f)
                        lineTo(w * 0.92f, h * 0.16f)
                        lineTo(w * 0.92f, h * 0.58f)
                        lineTo(w * 0.5f, h)
                        lineTo(w * 0.08f, h * 0.58f)
                        lineTo(w * 0.08f, h * 0.16f)
                        close()
                    }
                    drawPath(shield, color = Color(0xFF1E88E5))
                    drawPath(shield, color = Color(0xFF64B5F6), style = Stroke(width = 3f))
                    val mPath = Path().apply {
                        moveTo(w * 0.28f, h * 0.68f)
                        lineTo(w * 0.28f, h * 0.30f)
                        lineTo(w * 0.5f, h * 0.52f)
                        lineTo(w * 0.72f, h * 0.30f)
                        lineTo(w * 0.72f, h * 0.68f)
                    }
                    drawPath(mPath, color = Color.White, style = Stroke(width = 5f, cap = StrokeCap.Round))
                }
            }
            "nmap" -> {
                Canvas(modifier = Modifier.fillMaxSize(0.86f)) {
                    val w = this.size.width
                    val h = this.size.height
                    val eye = Path().apply {
                        moveTo(0f, h * 0.5f)
                        quadraticTo(w * 0.5f, h * 0.05f, w, h * 0.5f)
                        quadraticTo(w * 0.5f, h * 0.95f, 0f, h * 0.5f)
                        close()
                    }
                    drawPath(eye, color = Color(0xFF002838))
                    drawPath(eye, color = ElectricCyan, style = Stroke(width = 3f))
                    drawCircle(color = ElectricCyan, radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.5f))
                    drawCircle(color = Color(0xFF03151C), radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.5f))
                }
            }
            "wireshark" -> {
                Canvas(modifier = Modifier.fillMaxSize(0.84f)) {
                    val w = this.size.width
                    val h = this.size.height
                    val fin = Path().apply {
                        moveTo(w * 0.12f, h * 0.84f)
                        quadraticTo(w * 0.32f, h * 0.22f, w * 0.85f, h * 0.12f)
                        quadraticTo(w * 0.68f, h * 0.54f, w * 0.88f, h * 0.84f)
                        close()
                    }
                    drawPath(fin, brush = Brush.verticalGradient(listOf(Color(0xFF2979FF), Color(0xFF00B0FF))))
                    drawPath(fin, color = ElectricCyan, style = Stroke(width = 2.5f))
                }
            }
            "aircrack" -> {
                Icon(
                    imageVector = Icons.Filled.Wifi,
                    contentDescription = null,
                    tint = Color(0xFF29B6F6),
                    modifier = Modifier.fillMaxSize(0.8f)
                )
            }
            "hashcat" -> {
                Canvas(modifier = Modifier.fillMaxSize(0.82f)) {
                    val w = this.size.width
                    val h = this.size.height
                    // Crisp stylized cat silhouette
                    val cat = Path().apply {
                        moveTo(w * 0.28f, h * 0.90f)
                        lineTo(w * 0.32f, h * 0.45f)
                        lineTo(w * 0.28f, h * 0.22f)
                        lineTo(w * 0.36f, h * 0.10f)
                        lineTo(w * 0.42f, h * 0.20f)
                        lineTo(w * 0.58f, h * 0.20f)
                        lineTo(w * 0.64f, h * 0.10f)
                        lineTo(w * 0.72f, h * 0.22f)
                        lineTo(w * 0.68f, h * 0.45f)
                        lineTo(w * 0.72f, h * 0.90f)
                        close()
                    }
                    drawPath(cat, color = Color(0xFF1A2220))
                    drawPath(cat, color = Color(0xFFE0F2E9), style = Stroke(width = 3f))
                }
            }
            "burp" -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.78f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFF6D00)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.BugReport, contentDescription = null, tint = Color.White)
                }
            }
            "sqlmap" -> {
                Icon(
                    imageVector = Icons.Filled.Storage,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.fillMaxSize(0.78f)
                )
            }
            "nikto" -> {
                Icon(
                    imageVector = Icons.Filled.Radar,
                    contentDescription = null,
                    tint = Color(0xFF40C4FF),
                    modifier = Modifier.fillMaxSize(0.78f)
                )
            }
            "dirb" -> {
                Icon(
                    imageVector = Icons.Filled.FolderOpen,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.fillMaxSize(0.78f)
                )
            }
            "hydra" -> {
                Icon(
                    imageVector = Icons.Filled.Key,
                    contentDescription = null,
                    tint = CyberBlue,
                    modifier = Modifier.fillMaxSize(0.78f)
                )
            }
            "john" -> {
                Icon(
                    imageVector = Icons.Filled.Password,
                    contentDescription = null,
                    tint = Color(0xFFFF7043),
                    modifier = Modifier.fillMaxSize(0.78f)
                )
            }
            "gobuster" -> {
                Icon(
                    imageVector = Icons.Filled.TravelExplore,
                    contentDescription = null,
                    tint = p.neonPrimary,
                    modifier = Modifier.fillMaxSize(0.78f)
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Filled.Terminal,
                    contentDescription = null,
                    tint = p.neonPrimary,
                    modifier = Modifier.fillMaxSize(0.78f)
                )
            }
        }
    }
}

@Composable
fun TutorialArtworkBadge(
    artworkKey: String,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF040E08))
            .border(1.dp, p.borderMuted, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        when (artworkKey.lowercase()) {
            "termux" -> {
                Image(
                    painter = painterResource(id = R.drawable.img_termux_phone),
                    contentDescription = "Termux terminal graphic",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            "shield" -> {
                Image(
                    painter = painterResource(id = R.drawable.img_cyber_shield),
                    contentDescription = "Cyber security shield graphic",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            "hacker" -> {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_hacker),
                    contentDescription = "Ethical hacker graphic",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            "linux" -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.Terminal,
                        contentDescription = "Linux commands graphic",
                        tint = AmberGold,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        text = "LINUX",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        color = p.neonPrimary
                    )
                }
            }
            "nmap" -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(56.dp)) {
                        drawCircle(p.cyanAccent.copy(alpha = 0.25f), style = Stroke(2f))
                        drawCircle(p.cyanAccent.copy(alpha = 0.45f), radius = size.minDimension * 0.34f, style = Stroke(2f))
                        drawCircle(p.neonPrimary, radius = size.minDimension * 0.12f)
                        drawLine(p.cyanAccent, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1.5f)
                        drawLine(p.cyanAccent, Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 1.5f)
                    }
                }
            }
            "wireshark" -> {
                ToolVectorBadge(iconKey = "wireshark", size = 56.dp)
            }
            else -> {
                Icon(
                    imageVector = Icons.Filled.Code,
                    contentDescription = "Tutorial graphic",
                    tint = p.neonPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

@Composable
fun TutorialListItem(
    title: String,
    description: String,
    difficulty: String,
    durationMinutes: Int,
    artworkKey: String,
    hasVideo: Boolean,
    completedPercent: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val p = LocalDarkTerminalPalette.current
    NeonCard(
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TutorialArtworkBadge(
                artworkKey = artworkKey,
                modifier = Modifier.size(width = 92.dp, height = 68.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$durationMinutes min • $difficulty",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.neonPrimary
                    )
                    if (hasVideo) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = p.cyanAccent.copy(alpha = 0.16f),
                            border = BorderStroke(0.8.dp, p.cyanAccent.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "VIDEO",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.cyanAccent,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    if (completedPercent > 0) {
                        Text(
                            text = "$completedPercent%",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberGold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(p.neonPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open $title",
                    tint = Color(0xFF021609),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun StaySecureBanner(
    bannerText: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val p = LocalDarkTerminalPalette.current
    NeonCard(
        modifier = modifier.fillMaxWidth(),
        isHighlighted = true,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(p.neonPrimary.copy(alpha = 0.15f))
                    .border(1.2.dp, p.neonPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Ethical security shield",
                    tint = p.neonPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Stay Secure!",
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = bannerText,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.neonPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            // Minimal glowing cyber dot-matrix globe emblem
            Canvas(modifier = Modifier.size(width = 64.dp, height = 40.dp)) {
                val dotColor = p.neonPrimary.copy(alpha = 0.7f)
                val cols = 10
                val rows = 5
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val inCluster = (r in 1..3 && c in 1..3) || (r in 0..3 && c in 5..8)
                        if (inCluster) {
                            drawCircle(
                                color = dotColor,
                                radius = 2.dp.toPx(),
                                center = Offset(
                                    x = (c + 0.5f) * (size.width / cols),
                                    y = (r + 0.5f) * (size.height / rows)
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

enum class BottomNavTab(val label: String) {
    HOME("Home"),
    TUTORIALS("Tutorials"),
    TOOLS("Tools"),
    DOWNLOADS("Downloads"),
    ABOUT("About")
}

@Composable
fun DarkTerminalBottomBar(
    currentRoute: String,
    onNavigateTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(top = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            color = if (p.isDark) Color(0xF0041109) else p.surface,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            border = BorderStroke(1.2.dp, p.borderBright.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BottomNavItem(
                    label = "Home",
                    icon = if (currentRoute == "home") Icons.Filled.Home else Icons.Outlined.Home,
                    selected = currentRoute == "home",
                    onClick = { onNavigateTab(BottomNavTab.HOME) },
                    testTag = "nav_home",
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "Tutorials",
                    icon = if (currentRoute.startsWith("tutorial")) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                    selected = currentRoute.startsWith("tutorial"),
                    onClick = { onNavigateTab(BottomNavTab.TUTORIALS) },
                    testTag = "nav_tutorials",
                    modifier = Modifier.weight(1f)
                )
                // Spacer for central raised emblem
                Spacer(modifier = Modifier.width(68.dp))
                BottomNavItem(
                    label = "Downloads",
                    icon = if (currentRoute == "downloads") Icons.Filled.Download else Icons.Outlined.Download,
                    selected = currentRoute == "downloads",
                    onClick = { onNavigateTab(BottomNavTab.DOWNLOADS) },
                    testTag = "nav_downloads",
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "About",
                    icon = if (currentRoute == "about") Icons.Filled.Info else Icons.Outlined.Info,
                    selected = currentRoute == "about",
                    onClick = { onNavigateTab(BottomNavTab.ABOUT) },
                    testTag = "nav_about",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Raised center emblem action -> Opens Powerful Tools Hub
        val toolsSelected = currentRoute.startsWith("tools")
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-14).dp)
                .size(64.dp)
                .testTag("nav_tools_emblem")
                .shadow(
                    elevation = if (toolsSelected) 16.dp else 10.dp,
                    shape = CircleShape,
                    ambientColor = p.neonPrimary,
                    spotColor = p.neonPrimary
                )
                .clip(CircleShape)
                .background(Color(0xFF041209))
                .border(
                    width = if (toolsSelected) 2.5.dp else 1.8.dp,
                    color = if (toolsSelected) p.neonSecondary else p.neonPrimary,
                    shape = CircleShape
                )
                .clickable { onNavigateTab(BottomNavTab.TOOLS) },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_dark_terminal_emblem),
                contentDescription = "Open Powerful Tools Hub",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val tint = if (selected) p.neonPrimary else p.textSecondary
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun LoadingState(message: String = "Loading Dark Terminal...", modifier: Modifier = Modifier) {
    val p = LocalDarkTerminalPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = p.neonPrimary)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = message, style = MaterialTheme.typography.bodyMedium, color = p.textSecondary)
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    NeonCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = p.neonPrimary,
                modifier = Modifier.size(42.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = p.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = p.textSecondary,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(12.dp))
                GlowButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    NeonCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = null,
                tint = CrimsonError,
                modifier = Modifier.size(38.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = p.textPrimary,
                textAlign = TextAlign.Center
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(10.dp))
                GlowButton(text = "Retry", onClick = onRetry)
            }
        }
    }
}
