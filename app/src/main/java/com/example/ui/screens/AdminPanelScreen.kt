package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.config.AppConfigDefaults
import com.example.data.local.*
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.LocalDarkTerminalPalette
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun AdminPanelScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onLockAdmin: () -> Unit,
    onSaveTutorial: (TutorialEntity) -> Unit,
    onDeleteTutorial: (String) -> Unit,
    onSaveLesson: (LessonEntity) -> Unit,
    onSaveTool: (ToolEntity) -> Unit,
    onDeleteTool: (String) -> Unit,
    onSaveResource: (CatalogResourceEntity) -> Unit,
    onDeleteResource: (String) -> Unit,
    onSaveSiteConfig: (SiteConfigEntity) -> Unit,
    onClearAnalytics: () -> Unit,
    onResetCatalog: () -> Unit,
    onExportCatalogJson: suspend () -> String,
    onSyncRemoteCatalog: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Analytics", "Tutorials & Videos", "Tools", "Resources & Site")

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = "Admin & Analytics Studio",
            showBackButton = true,
            onLeadingClick = onBack,
            extraActionIcon = if (uiState.siteConfig.adminPinEnabled && uiState.adminUnlocked) Icons.Filled.Lock else null,
            extraActionDesc = "Lock Admin Panel",
            onExtraActionClick = onLockAdmin
        )

        if (uiState.siteConfig.adminPinEnabled && !uiState.adminUnlocked) {
            var pinInput by remember { mutableStateOf("") }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                NeonCard(
                    modifier = Modifier.widthIn(max = 420.dp),
                    isHighlighted = true
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = p.neonPrimary,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Admin PIN Required", style = MaterialTheme.typography.headlineSmall, color = p.textPrimary)
                    Text("Enter your configured Admin PIN to edit content or view analytics.", style = MaterialTheme.typography.bodySmall, color = p.textSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it },
                        label = { Text("Admin PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    GlowButton(
                        text = "Unlock Admin Panel",
                        onClick = { onVerifyPin(pinInput) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "unlock_admin_btn"
                    )
                }
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    CategoryChip(
                        label = label,
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        testTag = "admin_tab_$idx"
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminAnalyticsTab(
                    uiState = uiState,
                    onClearAnalytics = onClearAnalytics
                )
                1 -> AdminTutorialsTab(
                    uiState = uiState,
                    onSaveTutorial = onSaveTutorial,
                    onDeleteTutorial = onDeleteTutorial,
                    onSaveLesson = onSaveLesson
                )
                2 -> AdminToolsTab(
                    uiState = uiState,
                    onSaveTool = onSaveTool,
                    onDeleteTool = onDeleteTool
                )
                3 -> AdminSiteConfigTab(
                    uiState = uiState,
                    onSaveResource = onSaveResource,
                    onDeleteResource = onDeleteResource,
                    onSaveSiteConfig = onSaveSiteConfig,
                    onResetCatalog = onResetCatalog,
                    onExportCatalogJson = onExportCatalogJson,
                    onSyncRemoteCatalog = onSyncRemoteCatalog
                )
            }
        }
    }
}

@Composable
private fun AdminTutorialsTab(
    uiState: MainUiState,
    onSaveTutorial: (TutorialEntity) -> Unit,
    onDeleteTutorial: (String) -> Unit,
    onSaveLesson: (LessonEntity) -> Unit
) {
    val p = LocalDarkTerminalPalette.current
    var editingTutorial by remember { mutableStateOf<TutorialEntity?>(null) }
    var addingLessonFor by remember { mutableStateOf<TutorialEntity?>(null) }
    var deleteConfirm by remember { mutableStateOf<TutorialEntity?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlowButton(
                text = "Add New Tutorial / Video",
                leadingIcon = Icons.Filled.Add,
                onClick = {
                    editingTutorial = TutorialEntity(
                        id = "tut_${UUID.randomUUID().toString().take(6)}",
                        title = "",
                        shortTitle = "",
                        category = "Linux",
                        description = "",
                        synopsis = "",
                        difficulty = "Beginner",
                        durationMinutes = 12,
                        artworkKey = "termux",
                        isFeatured = true,
                        videoUrl = "",
                        learningOutcomesPipe = "Understand core concepts|Practice safely in a local lab",
                        sortOrder = uiState.tutorials.size + 1
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_add_tutorial_btn"
            )
        }

        items(uiState.tutorials, key = { it.id }) { tut ->
            val lessonCount = uiState.lessons.count { it.tutorialId == tut.id }
            NeonCard(isHighlighted = tut.isFeatured) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tut.title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                        Text(
                            text = "${tut.category} • ${tut.difficulty} • $lessonCount lessons" +
                                if (AppConfigDefaults.isValidHttpsUrl(tut.videoUrl)) " • Video linked" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.neonPrimary
                        )
                    }
                    IconButton(onClick = { addingLessonFor = tut }) {
                        Icon(Icons.Filled.PostAdd, contentDescription = "Add lesson", tint = p.cyanAccent)
                    }
                    IconButton(onClick = { editingTutorial = tut }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit tutorial", tint = p.neonPrimary)
                    }
                    IconButton(onClick = { deleteConfirm = tut }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete tutorial", tint = CrimsonError)
                    }
                }
            }
        }
    }

    editingTutorial?.let { initial ->
        TutorialEditorDialog(
            initial = initial,
            onDismiss = { editingTutorial = null },
            onSave = { updated ->
                onSaveTutorial(updated)
                editingTutorial = null
            }
        )
    }

    addingLessonFor?.let { tut ->
        LessonEditorDialog(
            tutorial = tut,
            nextOrder = uiState.lessons.count { it.tutorialId == tut.id } + 1,
            onDismiss = { addingLessonFor = null },
            onSave = { lesson ->
                onSaveLesson(lesson)
                addingLessonFor = null
            }
        )
    }

    deleteConfirm?.let { tut ->
        AlertDialog(
            onDismissRequest = { deleteConfirm = null },
            title = { Text("Delete Tutorial?") },
            text = { Text("Delete \"${tut.title}\" and all its lessons?") },
            confirmButton = {
                TextButton(onClick = { onDeleteTutorial(tut.id); deleteConfirm = null }) {
                    Text("Delete", color = CrimsonError)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirm = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TutorialEditorDialog(
    initial: TutorialEntity,
    onDismiss: () -> Unit,
    onSave: (TutorialEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var shortTitle by remember { mutableStateOf(initial.shortTitle) }
    var category by remember { mutableStateOf(initial.category) }
    var description by remember { mutableStateOf(initial.description) }
    var synopsis by remember { mutableStateOf(initial.synopsis) }
    var difficulty by remember { mutableStateOf(initial.difficulty) }
    var durationStr by remember { mutableStateOf(initial.durationMinutes.toString()) }
    var videoUrl by remember { mutableStateOf(initial.videoUrl) }
    var outcomes by remember { mutableStateOf(initial.learningOutcomesPipe) }
    var featured by remember { mutableStateOf(initial.isFeatured) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.title.isBlank()) "Create Tutorial" else "Edit Tutorial") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("admin_tut_title"))
                OutlinedTextField(value = shortTitle, onValueChange = { shortTitle = it }, label = { Text("Short Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Linux", "Security", "Networking").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Short Description *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = synopsis, onValueChange = { synopsis = it }, label = { Text("Full Synopsis") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Beginner", "Intermediate", "Advanced").forEach { diff ->
                        FilterChip(selected = difficulty == diff, onClick = { difficulty = diff }, label = { Text(diff) })
                    }
                }
                OutlinedTextField(value = durationStr, onValueChange = { durationStr = it }, label = { Text("Duration (minutes)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("Video URL (optional https://...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_tut_video_url")
                )
                OutlinedTextField(value = outcomes, onValueChange = { outcomes = it }, label = { Text("Outcomes (separate with |)") }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = featured, onCheckedChange = { featured = it })
                    Text("Featured on Home Carousel")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && description.isNotBlank(),
                onClick = {
                    onSave(
                        initial.copy(
                            title = title.trim(),
                            shortTitle = shortTitle.trim().ifBlank { title.trim().take(18) },
                            category = category,
                            description = description.trim(),
                            synopsis = synopsis.trim().ifBlank { description.trim() },
                            difficulty = difficulty,
                            durationMinutes = durationStr.toIntOrNull()?.coerceIn(1, 300) ?: 10,
                            videoUrl = videoUrl.trim(),
                            learningOutcomesPipe = outcomes.trim(),
                            isFeatured = featured
                        )
                    )
                },
                modifier = Modifier.testTag("admin_tut_save_btn")
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun LessonEditorDialog(
    tutorial: TutorialEntity,
    nextOrder: Int,
    onDismiss: () -> Unit,
    onSave: (LessonEntity) -> Unit
) {
    var title by remember { mutableStateOf("$nextOrder. ") }
    var body by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var safety by remember { mutableStateOf("Practice strictly on localhost or authorized labs.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Lesson to ${tutorial.shortTitle}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Lesson Title *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Lesson Content *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Safe Lab Command Example") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = safety, onValueChange = { safety = it }, label = { Text("Safety Note") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && body.isNotBlank(),
                onClick = {
                    onSave(
                        LessonEntity(
                            id = "${tutorial.id}_l_${UUID.randomUUID().toString().take(5)}",
                            tutorialId = tutorial.id,
                            orderIndex = nextOrder,
                            title = title.trim(),
                            contentMarkdown = body.trim(),
                            codeSnippet = code.trim(),
                            safetyNote = safety.trim()
                        )
                    )
                }
            ) { Text("Add Lesson") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AdminToolsTab(
    uiState: MainUiState,
    onSaveTool: (ToolEntity) -> Unit,
    onDeleteTool: (String) -> Unit
) {
    val p = LocalDarkTerminalPalette.current
    var editingTool by remember { mutableStateOf<ToolEntity?>(null) }
    var deleteConfirm by remember { mutableStateOf<ToolEntity?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlowButton(
                text = "Add New Security Tool",
                leadingIcon = Icons.Filled.Add,
                onClick = {
                    editingTool = ToolEntity(
                        id = "tool_${UUID.randomUUID().toString().take(6)}",
                        name = "",
                        category = "Scanning",
                        shortDescription = "",
                        purpose = "",
                        authorizedUse = "Use strictly inside owned or explicitly authorized lab networks.",
                        supportedPlatforms = "Linux, Termux",
                        prerequisites = "Basic networking knowledge",
                        androidLimitations = "Requires non-root lab configuration.",
                        officialDocsUrl = "",
                        iconKey = "nmap",
                        isPopular = false,
                        sortOrder = uiState.tools.size + 1
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_add_tool_btn"
            )
        }

        items(uiState.tools, key = { it.id }) { tool ->
            NeonCard(isHighlighted = tool.isPopular) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToolVectorBadge(iconKey = tool.iconKey, size = 36.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tool.name, style = MaterialTheme.typography.titleSmall, color = p.textPrimary)
                        Text("${tool.category} • ${if (tool.isPopular) "Popular" else "Standard"}", style = MaterialTheme.typography.labelSmall, color = p.neonPrimary)
                    }
                    IconButton(onClick = { editingTool = tool }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit tool", tint = p.neonPrimary)
                    }
                    IconButton(onClick = { deleteConfirm = tool }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete tool", tint = CrimsonError)
                    }
                }
            }
        }
    }

    editingTool?.let { initial ->
        ToolEditorDialog(
            initial = initial,
            onDismiss = { editingTool = null },
            onSave = { updated ->
                onSaveTool(updated)
                editingTool = null
            }
        )
    }

    deleteConfirm?.let { tool ->
        AlertDialog(
            onDismissRequest = { deleteConfirm = null },
            title = { Text("Delete Tool?") },
            text = { Text("Remove ${tool.name} from Tools Hub?") },
            confirmButton = {
                TextButton(onClick = { onDeleteTool(tool.id); deleteConfirm = null }) {
                    Text("Delete", color = CrimsonError)
                }
            },
            dismissButton = { TextButton(onClick = { deleteConfirm = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ToolEditorDialog(
    initial: ToolEntity,
    onDismiss: () -> Unit,
    onSave: (ToolEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var category by remember { mutableStateOf(initial.category) }
    var shortDesc by remember { mutableStateOf(initial.shortDescription) }
    var purpose by remember { mutableStateOf(initial.purpose) }
    var platforms by remember { mutableStateOf(initial.supportedPlatforms) }
    var limitations by remember { mutableStateOf(initial.androidLimitations) }
    var docsUrl by remember { mutableStateOf(initial.officialDocsUrl) }
    var popular by remember { mutableStateOf(initial.isPopular) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.name.isBlank()) "Add Tool" else "Edit ${initial.name}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tool Name *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Scanning", "Exploitation", "Wireless").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                OutlinedTextField(value = shortDesc, onValueChange = { shortDesc = it }, label = { Text("Short Description *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = purpose, onValueChange = { purpose = it }, label = { Text("Purpose") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = platforms, onValueChange = { platforms = it }, label = { Text("Supported Platforms") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = limitations, onValueChange = { limitations = it }, label = { Text("Android Limitations") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = docsUrl, onValueChange = { docsUrl = it }, label = { Text("Official Docs URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = popular, onCheckedChange = { popular = it })
                    Text("Show in Popular Tools on Home")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && shortDesc.isNotBlank(),
                onClick = {
                    onSave(
                        initial.copy(
                            name = name.trim(),
                            category = category,
                            shortDescription = shortDesc.trim(),
                            purpose = purpose.trim().ifBlank { shortDesc.trim() },
                            supportedPlatforms = platforms.trim(),
                            androidLimitations = limitations.trim(),
                            officialDocsUrl = docsUrl.trim(),
                            isPopular = popular
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AdminSiteConfigTab(
    uiState: MainUiState,
    onSaveResource: (CatalogResourceEntity) -> Unit,
    onDeleteResource: (String) -> Unit,
    onSaveSiteConfig: (SiteConfigEntity) -> Unit,
    onResetCatalog: () -> Unit,
    onExportCatalogJson: suspend () -> String,
    onSyncRemoteCatalog: (String) -> Unit
) {
    val p = LocalDarkTerminalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cfg = uiState.siteConfig

    var devName by remember(cfg) { mutableStateOf(cfg.developerName) }
    var websiteUrl by remember(cfg) { mutableStateOf(cfg.websiteUrl) }
    var supportEmail by remember(cfg) { mutableStateOf(cfg.supportEmail) }
    var telegramUrl by remember(cfg) { mutableStateOf(cfg.telegramUrl) }
    var discordUrl by remember(cfg) { mutableStateOf(cfg.discordUrl) }
    var youtubeUrl by remember(cfg) { mutableStateOf(cfg.youtubeUrl) }
    var facebookUrl by remember(cfg) { mutableStateOf(cfg.facebookUrl) }
    var bannerText by remember(cfg) { mutableStateOf(cfg.safetyBannerText) }
    var remoteCatalogUrl by remember(cfg) { mutableStateOf(cfg.remoteCatalogUrl) }
    var pinEnabled by remember(cfg) { mutableStateOf(cfg.adminPinEnabled) }
    var pinCode by remember(cfg) { mutableStateOf(cfg.adminPinCode) }

    var editingResource by remember { mutableStateOf<CatalogResourceEntity?>(null) }
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            NeonCard(isHighlighted = true) {
                Text("Website, Community & Security Config", style = MaterialTheme.typography.titleMedium, color = p.neonPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = devName, onValueChange = { devName = it }, label = { Text("Developer / Organization Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = websiteUrl, onValueChange = { websiteUrl = it }, label = { Text("Website URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = supportEmail, onValueChange = { supportEmail = it }, label = { Text("Support Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = telegramUrl, onValueChange = { telegramUrl = it }, label = { Text("Telegram Invite URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = discordUrl, onValueChange = { discordUrl = it }, label = { Text("Discord Invite URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = youtubeUrl, onValueChange = { youtubeUrl = it }, label = { Text("YouTube Channel URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = facebookUrl, onValueChange = { facebookUrl = it }, label = { Text("Facebook Page URL (https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = bannerText, onValueChange = { bannerText = it }, label = { Text("Safety Banner Message") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = remoteCatalogUrl, onValueChange = { remoteCatalogUrl = it }, label = { Text("Remote JSON Catalog URL (optional https://...)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = pinEnabled, onCheckedChange = { pinEnabled = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Require PIN for Admin Panel", style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
                }
                if (pinEnabled) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = pinCode, onValueChange = { pinCode = it }, label = { Text("Admin PIN Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                Spacer(modifier = Modifier.height(10.dp))
                GlowButton(
                    text = "Save Site Configuration",
                    leadingIcon = Icons.Filled.Save,
                    onClick = {
                        onSaveSiteConfig(
                            cfg.copy(
                                developerName = devName.trim(),
                                websiteUrl = websiteUrl.trim(),
                                supportEmail = supportEmail.trim(),
                                telegramUrl = telegramUrl.trim(),
                                discordUrl = discordUrl.trim(),
                                youtubeUrl = youtubeUrl.trim(),
                                facebookUrl = facebookUrl.trim(),
                                safetyBannerText = bannerText.trim().ifBlank { AppConfigDefaults.DEFAULT_SAFETY_BANNER },
                                remoteCatalogUrl = remoteCatalogUrl.trim(),
                                adminPinEnabled = pinEnabled,
                                adminPinCode = pinCode.trim().ifBlank { AppConfigDefaults.DEFAULT_ADMIN_PIN }
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_save_config_btn"
                )
                if (AppConfigDefaults.isValidHttpsUrl(remoteCatalogUrl)) {
                    Spacer(modifier = Modifier.height(8.dp))
                    GlowButton(
                        text = "Sync Remote Catalog Now",
                        leadingIcon = Icons.Filled.Sync,
                        outlined = true,
                        onClick = { onSyncRemoteCatalog(remoteCatalogUrl) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionHeader("Download Catalog (${uiState.catalogResources.size})", Icons.Filled.CloudDownload, modifier = Modifier.weight(1f))
                TextButton(
                    onClick = {
                        editingResource = CatalogResourceEntity(
                            id = "res_${UUID.randomUUID().toString().take(6)}",
                            title = "",
                            category = "Resources",
                            description = "",
                            httpsUrl = "https://",
                            fileName = "guide.md",
                            mimeType = "text/markdown",
                            expectedSizeLabel = "",
                            sha256 = "",
                            publisher = ""
                        )
                    }
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = p.neonPrimary)
                    Text("Add", color = p.neonPrimary)
                }
            }
        }

        items(uiState.catalogResources, key = { it.id }) { res ->
            NeonCard(contentPadding = PaddingValues(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(res.title, style = MaterialTheme.typography.titleSmall, color = p.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${res.fileName} • ${res.category}", style = MaterialTheme.typography.labelSmall, color = p.neonPrimary)
                    }
                    IconButton(onClick = { editingResource = res }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit resource", tint = p.neonPrimary)
                    }
                    IconButton(onClick = { onDeleteResource(res.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete resource", tint = CrimsonError)
                    }
                }
            }
        }

        item {
            NeonCard {
                Text("Backup & Maintenance", style = MaterialTheme.typography.titleMedium, color = AmberGold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlowButton(
                        text = "Export JSON",
                        leadingIcon = Icons.Filled.Share,
                        outlined = true,
                        onClick = {
                            scope.launch {
                                val json = onExportCatalogJson()
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_TEXT, json)
                                    putExtra(Intent.EXTRA_SUBJECT, "Dark Terminal Catalog Backup")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Export Catalog JSON"))
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GlowButton(
                        text = "Reset Defaults",
                        leadingIcon = Icons.Filled.Restore,
                        outlined = true,
                        onClick = { confirmReset = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    editingResource?.let { res ->
        var title by remember { mutableStateOf(res.title) }
        var category by remember { mutableStateOf(res.category) }
        var url by remember { mutableStateOf(res.httpsUrl) }
        var fileName by remember { mutableStateOf(res.fileName) }
        var desc by remember { mutableStateOf(res.description) }
        var publisher by remember { mutableStateOf(res.publisher) }

        AlertDialog(
            onDismissRequest = { editingResource = null },
            title = { Text("Downloadable Resource") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Tools", "Scripts", "Resources").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Trusted HTTPS URL *") }, singleLine = true)
                    OutlinedTextField(value = fileName, onValueChange = { fileName = it }, label = { Text("File Name *") }, singleLine = true)
                    OutlinedTextField(value = publisher, onValueChange = { publisher = it }, label = { Text("Publisher / Source") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank() && AppConfigDefaults.isValidHttpsUrl(url) && fileName.isNotBlank(),
                    onClick = {
                        onSaveResource(
                            res.copy(
                                title = title.trim(),
                                category = category,
                                httpsUrl = url.trim(),
                                fileName = fileName.trim(),
                                description = desc.trim(),
                                publisher = publisher.trim()
                            )
                        )
                        editingResource = null
                    }
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingResource = null }) { Text("Cancel") } }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset Starter Catalog?") },
            text = { Text("This restores default starter tutorials, tools, cyber security topics, and resource links.") },
            confirmButton = {
                TextButton(onClick = { onResetCatalog(); confirmReset = false }) {
                    Text("Reset", color = CrimsonError)
                }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }
}
