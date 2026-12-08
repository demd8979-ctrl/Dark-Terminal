package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.config.AppConfigDefaults
import com.example.data.local.LessonEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.TutorialEntity
import com.example.ui.MainUiState
import com.example.ui.components.*
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.LocalDarkTerminalPalette
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@Composable
fun TutorialsListScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onSelectFilter: (String) -> Unit,
    onOpenTutorial: (TutorialEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val filters = listOf("All", "Linux", "Security", "Networking")

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = "Tutorials & Guides",
            showBackButton = true,
            onLeadingClick = onBack,
            onSearchClick = onOpenSearch
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { cat ->
                    CategoryChip(
                        label = cat,
                        selected = uiState.tutorialCategoryFilter == cat,
                        onClick = { onSelectFilter(cat) },
                        testTag = "tutorial_filter_$cat"
                    )
                }
            }

            when {
                uiState.isLoading -> LoadingState()
                uiState.filteredTutorials.isEmpty() -> {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyState(
                            icon = Icons.Filled.MenuBook,
                            title = "No tutorials in ${uiState.tutorialCategoryFilter}",
                            subtitle = "Try another filter or add a new tutorial from the Admin Panel.",
                            actionLabel = "Show All",
                            onAction = { onSelectFilter("All") }
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(uiState.filteredTutorials, key = { it.id }) { tut ->
                            TutorialListItem(
                                title = tut.title,
                                description = tut.description,
                                difficulty = tut.difficulty,
                                durationMinutes = tut.durationMinutes,
                                artworkKey = tut.artworkKey,
                                hasVideo = AppConfigDefaults.isValidHttpsUrl(tut.videoUrl),
                                completedPercent = uiState.tutorialCompletionPercent(tut.id),
                                onClick = { onOpenTutorial(tut) },
                                testTag = "tutorial_row_${tut.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TutorialDetailScreen(
    tutorial: TutorialEntity?,
    uiState: MainUiState,
    onBack: () -> Unit,
    onStartTutorial: (TutorialEntity) -> Unit,
    onToggleBookmark: (TutorialEntity) -> Unit,
    onViewAllTutorials: () -> Unit,
    onOpenRelatedTutorial: (TutorialEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val context = LocalContext.current

    if (tutorial == null) {
        Column(modifier = modifier.fillMaxSize()) {
            NeonTopBar(subtitle = "Tutorial Details", showBackButton = true, onLeadingClick = onBack)
            Box(modifier = Modifier.padding(16.dp)) {
                ErrorState(message = "Tutorial not found.", onRetry = onBack)
            }
        }
        return
    }

    val isBookmarked = uiState.bookmarks.any { it.targetType == "TUTORIAL" && it.targetId == tutorial.id }
    val completionPct = uiState.tutorialCompletionPercent(tutorial.id)
    val viewCount = uiState.tutorialViewCount(tutorial.id)
    val outcomes = tutorial.learningOutcomesPipe.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    val related = uiState.tutorials.filter { it.id != tutorial.id }.take(3)
    val hasVideo = AppConfigDefaults.isValidHttpsUrl(tutorial.videoUrl)

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = tutorial.shortTitle,
            showBackButton = true,
            onLeadingClick = onBack,
            extraActionIcon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            extraActionDesc = if (isBookmarked) "Remove bookmark" else "Bookmark tutorial",
            onExtraActionClick = { onToggleBookmark(tutorial) }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                NeonCard(isHighlighted = true, contentPadding = PaddingValues(12.dp)) {
                    TutorialArtworkBadge(
                        artworkKey = tutorial.artworkKey,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = tutorial.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = p.textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tutorial.synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = p.textSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MetaChip(Icons.Filled.Schedule, "${tutorial.durationMinutes} min")
                        MetaChip(Icons.Filled.Visibility, if (viewCount > 0) "$viewCount tracked" else "Offline ready")
                        MetaChip(Icons.Filled.Person, tutorial.difficulty)
                    }
                    if (completionPct > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { completionPct / 100f },
                            color = p.neonPrimary,
                            trackColor = p.borderMuted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Progress: $completionPct% completed",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.neonPrimary
                        )
                    }
                }
            }

            if (hasVideo) {
                item {
                    NeonCard(isHighlighted = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OndemandVideo,
                                contentDescription = null,
                                tint = p.cyanAccent,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Video Walkthrough Available",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = p.textPrimary
                                )
                                Text(
                                    text = "Watch the instructor video configured for this tutorial.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.textSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            GlowButton(
                                text = "Watch",
                                leadingIcon = Icons.Filled.PlayArrow,
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(tutorial.videoUrl))
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }

            if (outcomes.isNotEmpty()) {
                item {
                    NeonCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.PlaylistAddCheck,
                                contentDescription = null,
                                tint = p.neonPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "What You'll Learn?",
                                style = MaterialTheme.typography.titleMedium,
                                color = p.neonPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        outcomes.forEach { outcome ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = p.neonPrimary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = outcome,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = p.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            item {
                GlowButton(
                    text = if (completionPct in 1..99) "Resume Tutorial" else "Start Tutorial",
                    leadingIcon = Icons.Filled.PlayArrow,
                    onClick = { onStartTutorial(tutorial) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "start_tutorial_button"
                )
            }

            if (related.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Related Tutorials",
                        icon = Icons.Filled.AutoStories,
                        actionLabel = "View All",
                        onActionClick = onViewAllTutorials
                    )
                }
                items(related, key = { it.id }) { rel ->
                    TutorialListItem(
                        title = rel.title,
                        description = rel.description,
                        difficulty = rel.difficulty,
                        durationMinutes = rel.durationMinutes,
                        artworkKey = rel.artworkKey,
                        hasVideo = AppConfigDefaults.isValidHttpsUrl(rel.videoUrl),
                        completedPercent = uiState.tutorialCompletionPercent(rel.id),
                        onClick = { onOpenRelatedTutorial(rel) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    val p = LocalDarkTerminalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = p.neonPrimary, modifier = Modifier.size(15.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = p.textPrimary)
    }
}

@Composable
fun LessonPlayerScreen(
    tutorial: TutorialEntity?,
    lessons: List<LessonEntity>,
    questions: List<QuizQuestionEntity>,
    uiState: MainUiState,
    onBack: () -> Unit,
    onMarkLessonComplete: (LessonEntity, Boolean) -> Unit,
    onSaveNote: (String, String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onSubmitQuiz: (String, Int, Int) -> Unit,
    onConfirmLabAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    if (tutorial == null) {
        Column(modifier = modifier.fillMaxSize()) {
            NeonTopBar(subtitle = "Lesson Reader", showBackButton = true, onLeadingClick = onBack)
            Box(modifier = Modifier.padding(16.dp)) {
                ErrorState("Tutorial could not be loaded.", onRetry = onBack)
            }
        }
        return
    }

    // Resume from first incomplete lesson if available
    val initialIdx = remember(tutorial.id, lessons.size) {
        val completedIds = uiState.lessonProgress.filter { it.isCompleted }.map { it.lessonId }.toSet()
        val firstIncomplete = lessons.indexOfFirst { it.id !in completedIds }
        if (firstIncomplete >= 0) firstIncomplete else 0
    }

    var currentIndex by remember(tutorial.id) { mutableIntStateOf(initialIdx) }
    var showTocDialog by remember { mutableStateOf(false) }
    var showQuizMode by remember { mutableStateOf(false) }
    var showNoteInput by remember { mutableStateOf(false) }
    var noteDraft by remember { mutableStateOf("") }
    var showLabWarningDialog by remember { mutableStateOf(false) }
    var copiedFeedback by remember { mutableStateOf(false) }

    // Text-to-Speech setup with safe lifecycle cleanup
    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val safeIndex = currentIndex.coerceIn(0, (lessons.size - 1).coerceAtLeast(0))
    val currentLesson = lessons.getOrNull(safeIndex)
    val isCurrentCompleted = currentLesson != null &&
        uiState.lessonProgress.any { it.lessonId == currentLesson.id && it.isCompleted }

    Column(modifier = modifier.fillMaxSize()) {
        NeonTopBar(
            subtitle = if (showQuizMode) "${tutorial.shortTitle} • Quiz" else "${tutorial.shortTitle} • Lesson ${safeIndex + 1}/${lessons.size.coerceAtLeast(1)}",
            showBackButton = true,
            onLeadingClick = {
                tts.stop()
                isSpeaking = false
                onBack()
            },
            extraActionIcon = Icons.Filled.Toc,
            extraActionDesc = "Table of contents",
            onExtraActionClick = { showTocDialog = true }
        )

        if (lessons.isEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                EmptyState(
                    icon = Icons.Filled.Article,
                    title = "No lessons added yet",
                    subtitle = "Add lessons to this tutorial from the Admin Panel."
                )
            }
            return
        }

        // Mode switcher (Lesson Reader vs Knowledge Quiz)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryChip(
                label = "Lesson Reader",
                selected = !showQuizMode,
                onClick = { showQuizMode = false },
                modifier = Modifier.weight(1f)
            )
            CategoryChip(
                label = "Knowledge Check (${questions.size})",
                selected = showQuizMode,
                onClick = {
                    tts.stop()
                    isSpeaking = false
                    showQuizMode = true
                },
                modifier = Modifier.weight(1f),
                testTag = "open_quiz_tab"
            )
        }

        if (showQuizMode) {
            QuizSection(
                tutorialId = tutorial.id,
                questions = questions,
                previousAttempts = uiState.quizAttempts.filter { it.tutorialId == tutorial.id },
                onSubmitQuiz = onSubmitQuiz,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally)
            )
        } else if (currentLesson != null) {
            val lessonNotes = uiState.notes.filter { it.lessonId == currentLesson.id }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val doneCount = lessons.count { l ->
                        uiState.lessonProgress.any { it.lessonId == l.id && it.isCompleted }
                    }
                    LinearProgressIndicator(
                        progress = { doneCount.toFloat() / lessons.size.toFloat() },
                        color = p.neonPrimary,
                        trackColor = p.borderMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$doneCount of ${lessons.size} lessons completed",
                            style = MaterialTheme.typography.labelSmall,
                            color = p.textSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(
                                onClick = {
                                    if (isSpeaking) {
                                        tts.stop()
                                        isSpeaking = false
                                    } else if (ttsReady) {
                                        tts.setSpeechRate(uiState.settings.ttsSpeechRate)
                                        tts.speak(
                                            "${currentLesson.title}. ${currentLesson.contentMarkdown}",
                                            TextToSpeech.QUEUE_FLUSH,
                                            null,
                                            currentLesson.id
                                        )
                                        isSpeaking = true
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read lesson aloud",
                                    tint = p.neonPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isSpeaking) "Stop Audio" else "Read Aloud", color = p.neonPrimary)
                            }
                        }
                    }
                }

                item {
                    NeonCard(isHighlighted = true) {
                        Text(
                            text = currentLesson.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = p.textPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentLesson.contentMarkdown,
                            style = MaterialTheme.typography.bodyLarge,
                            color = p.textSecondary
                        )
                    }
                }

                if (currentLesson.codeSnippet.isNotBlank()) {
                    item {
                        NeonCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LAB COMMAND EXAMPLE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = p.neonPrimary
                                )
                                TextButton(
                                    onClick = {
                                        if (!uiState.settings.labAuthorizationConfirmed) {
                                            showLabWarningDialog = true
                                        } else {
                                            clipboard.setText(AnnotatedString(currentLesson.codeSnippet))
                                            copiedFeedback = true
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "Copy command",
                                        tint = p.neonPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (copiedFeedback) "Copied" else "Copy", color = p.neonPrimary)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(p.codeBg)
                                    .border(1.dp, p.borderMuted, RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = currentLesson.codeSnippet,
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = p.neonSecondary
                                )
                            }
                        }
                    }
                }

                if (currentLesson.safetyNote.isNotBlank()) {
                    item {
                        NeonCard(
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = AmberGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ethical Safety Note: ${currentLesson.safetyNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.textPrimary
                                )
                            }
                        }
                    }
                }

                // Lesson Actions: Complete + Add Note
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlowButton(
                            text = if (isCurrentCompleted) "Completed ✓" else "Mark Complete",
                            leadingIcon = if (isCurrentCompleted) Icons.Filled.CheckCircle else Icons.Filled.Done,
                            outlined = isCurrentCompleted,
                            onClick = { onMarkLessonComplete(currentLesson, !isCurrentCompleted) },
                            modifier = Modifier.weight(1f),
                            testTag = "mark_lesson_complete_btn"
                        )
                        GlowButton(
                            text = "Add Note",
                            leadingIcon = Icons.Filled.EditNote,
                            outlined = true,
                            onClick = { showNoteInput = !showNoteInput },
                            modifier = Modifier.weight(1f),
                            testTag = "toggle_note_btn"
                        )
                    }
                }

                if (showNoteInput) {
                    item {
                        NeonCard {
                            OutlinedTextField(
                                value = noteDraft,
                                onValueChange = { noteDraft = it },
                                label = { Text("Your study note") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lesson_note_input"),
                                minLines = 2
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                GlowButton(
                                    text = "Save Note",
                                    enabled = noteDraft.isNotBlank(),
                                    onClick = {
                                        onSaveNote(tutorial.id, currentLesson.id, noteDraft)
                                        noteDraft = ""
                                        showNoteInput = false
                                    },
                                    testTag = "save_note_btn"
                                )
                            }
                        }
                    }
                }

                if (lessonNotes.isNotEmpty()) {
                    item {
                        NeonCard {
                            Text(
                                text = "Saved Notes (${lessonNotes.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = p.neonPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            lessonNotes.forEach { note ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "• ${note.content}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = p.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onDeleteNote(note.id) }) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete note",
                                            tint = CrimsonError,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Previous / Next Lesson Navigation
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlowButton(
                            text = "Previous",
                            leadingIcon = Icons.AutoMirrored.Filled.ArrowBack,
                            outlined = true,
                            enabled = safeIndex > 0,
                            onClick = {
                                tts.stop()
                                isSpeaking = false
                                copiedFeedback = false
                                currentIndex = (safeIndex - 1).coerceAtLeast(0)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        if (safeIndex < lessons.lastIndex) {
                            GlowButton(
                                text = "Next Lesson",
                                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = {
                                    tts.stop()
                                    isSpeaking = false
                                    copiedFeedback = false
                                    currentIndex = safeIndex + 1
                                },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            GlowButton(
                                text = "Take Quiz",
                                trailingIcon = Icons.Filled.Quiz,
                                onClick = {
                                    tts.stop()
                                    isSpeaking = false
                                    showQuizMode = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTocDialog) {
        AlertDialog(
            onDismissRequest = { showTocDialog = false },
            title = { Text("Lesson Outline") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lessons.forEachIndexed { idx, l ->
                        val done = uiState.lessonProgress.any { it.lessonId == l.id && it.isCompleted }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    currentIndex = idx
                                    showQuizMode = false
                                    showTocDialog = false
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (done) p.neonPrimary else p.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = l.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (idx == safeIndex) p.neonPrimary else p.textPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTocDialog = false }) { Text("Close") }
            }
        )
    }

    if (showLabWarningDialog) {
        AlertDialog(
            onDismissRequest = { showLabWarningDialog = false },
            icon = { Icon(Icons.Filled.Shield, contentDescription = null, tint = p.neonPrimary) },
            title = { Text("Authorized Lab Scope Confirmation") },
            text = {
                Text(
                    "Confirm that you will run commands from Dark Terminal strictly on localhost (127.0.0.1), your own isolated lab VMs, or systems where you hold explicit written permission."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onConfirmLabAuth()
                        currentLesson?.let {
                            clipboard.setText(AnnotatedString(it.codeSnippet))
                            copiedFeedback = true
                        }
                        showLabWarningDialog = false
                    }
                ) {
                    Text("I Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLabWarningDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun QuizSection(
    tutorialId: String,
    questions: List<QuizQuestionEntity>,
    previousAttempts: List<com.example.data.local.QuizAttemptEntity>,
    onSubmitQuiz: (String, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalDarkTerminalPalette.current
    var selections by remember(tutorialId) { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var submitted by remember(tutorialId) { mutableStateOf(false) }

    if (questions.isEmpty()) {
        Box(modifier = modifier.padding(16.dp)) {
            EmptyState(
                icon = Icons.Filled.Quiz,
                title = "No quiz questions yet",
                subtitle = "Add quiz questions for this tutorial in the Admin Panel."
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (previousAttempts.isNotEmpty()) {
            val latest = previousAttempts.first()
            item {
                NeonCard(contentPadding = PaddingValues(12.dp)) {
                    Text(
                        text = "Last Recorded Score: ${latest.score}/${latest.totalQuestions}",
                        style = MaterialTheme.typography.titleSmall,
                        color = p.neonPrimary
                    )
                }
            }
        }

        items(questions, key = { it.id }) { q ->
            val options = q.optionsPipe.split("|")
            val selectedIdx = selections[q.id]
            NeonCard(isHighlighted = submitted && selectedIdx == q.correctIndex) {
                Text(
                    text = q.question,
                    style = MaterialTheme.typography.titleMedium,
                    color = p.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                options.forEachIndexed { idx, opt ->
                    val isSelected = selectedIdx == idx
                    val isCorrect = idx == q.correctIndex
                    val bgColor = when {
                        submitted && isCorrect -> p.neonPrimary.copy(alpha = 0.2f)
                        submitted && isSelected && !isCorrect -> CrimsonError.copy(alpha = 0.2f)
                        isSelected -> p.neonPrimary.copy(alpha = 0.14f)
                        else -> Color.Transparent
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(
                                1.dp,
                                if (isSelected) p.neonPrimary else p.borderMuted,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable(enabled = !submitted) {
                                selections = selections + (q.id to idx)
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = if (!submitted) ({ selections = selections + (q.id to idx) }) else null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.textPrimary
                        )
                    }
                }
                if (submitted) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = q.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedIdx == q.correctIndex) p.neonPrimary else AmberGold
                    )
                }
            }
        }

        item {
            if (!submitted) {
                GlowButton(
                    text = "Submit Answers",
                    enabled = selections.size == questions.size,
                    onClick = {
                        val score = questions.count { selections[it.id] == it.correctIndex }
                        submitted = true
                        onSubmitQuiz(tutorialId, score, questions.size)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "submit_quiz_button"
                )
            } else {
                val score = questions.count { selections[it.id] == it.correctIndex }
                NeonCard(isHighlighted = true) {
                    Text(
                        text = "Quiz Score: $score / ${questions.size}",
                        style = MaterialTheme.typography.titleLarge,
                        color = p.neonPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GlowButton(
                        text = "Retake Quiz",
                        outlined = true,
                        onClick = {
                            selections = emptyMap()
                            submitted = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
