package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.DarkTerminalRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AnalyticsSummary(
    val totalEvents: Int = 0,
    val totalScreenViews: Int = 0,
    val tutorialViewsCount: Int = 0,
    val lessonCompletionsCount: Int = 0,
    val toolViewsCount: Int = 0,
    val downloadsCompletedCount: Int = 0,
    val averageQuizPercent: Int = 0,
    val topTutorials: List<Pair<String, Int>> = emptyList(),
    val topTools: List<Pair<String, Int>> = emptyList(),
    val eventsByCategory: List<Pair<String, Int>> = emptyList()
)

data class SearchResults(
    val tutorials: List<TutorialEntity> = emptyList(),
    val lessons: List<LessonEntity> = emptyList(),
    val tools: List<ToolEntity> = emptyList(),
    val cyberTopics: List<CyberTopicEntity> = emptyList(),
    val resources: List<CatalogResourceEntity> = emptyList()
) {
    val isEmpty: Boolean
        get() = tutorials.isEmpty() && lessons.isEmpty() && tools.isEmpty() &&
            cyberTopics.isEmpty() && resources.isEmpty()
}

data class MainUiState(
    val isLoading: Boolean = true,
    val tutorials: List<TutorialEntity> = emptyList(),
    val lessons: List<LessonEntity> = emptyList(),
    val quizQuestions: List<QuizQuestionEntity> = emptyList(),
    val quizAttempts: List<QuizAttemptEntity> = emptyList(),
    val tools: List<ToolEntity> = emptyList(),
    val cyberTopics: List<CyberTopicEntity> = emptyList(),
    val catalogResources: List<CatalogResourceEntity> = emptyList(),
    val downloads: List<DownloadRecordEntity> = emptyList(),
    val lessonProgress: List<LessonProgressEntity> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val siteConfig: SiteConfigEntity = SeedData.defaultSiteConfig(),
    val settings: AppSettings = AppSettings(),
    val recentAnalytics: List<AnalyticsEventEntity> = emptyList(),
    val analyticsSummary: AnalyticsSummary = AnalyticsSummary(),
    val tutorialCategoryFilter: String = "All",
    val toolCategoryFilter: String = "All",
    val selectedToolId: String? = null,
    val downloadCategoryFilter: String = "All",
    val searchQuery: String = "",
    val debouncedQuery: String = "",
    val adminUnlocked: Boolean = false,
    val statusMessage: String? = null
) {
    val filteredTutorials: List<TutorialEntity>
        get() = if (tutorialCategoryFilter == "All") tutorials
        else tutorials.filter { it.category.equals(tutorialCategoryFilter, ignoreCase = true) }

    val featuredTutorials: List<TutorialEntity>
        get() = tutorials.filter { it.isFeatured }.ifEmpty { tutorials.take(3) }

    val popularTools: List<ToolEntity>
        get() = tools.filter { it.isPopular }.ifEmpty { tools.take(5) }

    val filteredTools: List<ToolEntity>
        get() = if (toolCategoryFilter == "All") tools
        else tools.filter { it.category.equals(toolCategoryFilter, ignoreCase = true) }

    val activeSelectedTool: ToolEntity?
        get() = filteredTools.firstOrNull { it.id == selectedToolId }
            ?: filteredTools.firstOrNull()
            ?: tools.firstOrNull()

    val filteredCatalogResources: List<CatalogResourceEntity>
        get() = if (downloadCategoryFilter == "All") catalogResources
        else catalogResources.filter { it.category.equals(downloadCategoryFilter, ignoreCase = true) }

    val filteredDownloads: List<DownloadRecordEntity>
        get() = if (downloadCategoryFilter == "All") downloads
        else downloads.filter { it.category.equals(downloadCategoryFilter, ignoreCase = true) }

    val searchResults: SearchResults
        get() {
            val q = debouncedQuery.trim().lowercase()
            if (q.isBlank()) return SearchResults()
            return SearchResults(
                tutorials = tutorials.filter {
                    it.title.lowercase().contains(q) ||
                        it.description.lowercase().contains(q) ||
                        it.category.lowercase().contains(q)
                },
                lessons = lessons.filter {
                    it.title.lowercase().contains(q) ||
                        it.contentMarkdown.lowercase().contains(q) ||
                        it.codeSnippet.lowercase().contains(q)
                },
                tools = tools.filter {
                    it.name.lowercase().contains(q) ||
                        it.shortDescription.lowercase().contains(q) ||
                        it.category.lowercase().contains(q)
                },
                cyberTopics = cyberTopics.filter {
                    it.title.lowercase().contains(q) ||
                        it.summary.lowercase().contains(q)
                },
                resources = catalogResources.filter {
                    it.title.lowercase().contains(q) ||
                        it.description.lowercase().contains(q) ||
                        it.fileName.lowercase().contains(q)
                }
            )
        }

    fun tutorialCompletionPercent(tutorialId: String): Int {
        val total = lessons.count { it.tutorialId == tutorialId }
        if (total == 0) return 0
        val completed = lessonProgress.count { it.tutorialId == tutorialId && it.isCompleted }
        return ((completed * 100f) / total).toInt().coerceIn(0, 100)
    }

    fun tutorialViewCount(tutorialId: String): Int {
        return recentAnalytics.count { it.eventType == "TUTORIAL_VIEW" && it.targetId == tutorialId }
    }
}

private data class FilterSelectionState(
    val tutorialCategory: String = "All",
    val toolCategory: String = "All",
    val selectedToolId: String? = null,
    val downloadCategory: String = "All",
    val searchQuery: String = "",
    val debouncedQuery: String = "",
    val adminUnlocked: Boolean = false,
    val statusMessage: String? = null
)

@OptIn(FlowPreview::class)
class MainViewModel(
    private val repository: DarkTerminalRepository
) : ViewModel() {

    private val filterState = MutableStateFlow(FilterSelectionState())
    private val searchInputFlow = MutableStateFlow("")

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            searchInputFlow
                .debounce(220L)
                .distinctUntilChanged()
                .collect { q ->
                    filterState.update { it.copy(debouncedQuery = q) }
                    if (q.trim().length >= 2) {
                        repository.trackEvent("SEARCH_QUERY", q.trim(), q.trim())
                    }
                }
        }
    }

    private val coreDataFlow = combine(
        repository.tutorials,
        repository.lessons,
        repository.quizQuestions,
        repository.quizAttempts,
        repository.tools
    ) { tutorials, lessons, quizQuestions, quizAttempts, tools ->
        CoreLearningBundle(tutorials, lessons, quizQuestions, quizAttempts, tools)
    }

    private val secondaryDataFlow = combine(
        repository.cyberTopics,
        repository.catalogResources,
        repository.downloads,
        repository.lessonProgress,
        repository.bookmarks
    ) { topics, resources, downloads, progress, bookmarks ->
        SecondaryBundle(topics, resources, downloads, progress, bookmarks)
    }

    private val metaDataFlow = combine(
        repository.notes,
        repository.siteConfig,
        repository.settings,
        repository.allAnalytics
    ) { notes, siteConfig, settings, analytics ->
        MetaBundle(notes, siteConfig, settings, analytics)
    }

    val uiState: StateFlow<MainUiState> = combine(
        coreDataFlow,
        secondaryDataFlow,
        metaDataFlow,
        filterState
    ) { core, secondary, meta, filters ->
        val summary = computeAnalyticsSummary(
            events = meta.analytics,
            tutorials = core.tutorials,
            tools = core.tools,
            quizAttempts = core.quizAttempts,
            downloads = secondary.downloads
        )
        MainUiState(
            isLoading = false,
            tutorials = core.tutorials,
            lessons = core.lessons,
            quizQuestions = core.quizQuestions,
            quizAttempts = core.quizAttempts,
            tools = core.tools,
            cyberTopics = secondary.topics,
            catalogResources = secondary.resources,
            downloads = secondary.downloads,
            lessonProgress = secondary.progress,
            bookmarks = secondary.bookmarks,
            notes = meta.notes,
            siteConfig = meta.siteConfig,
            settings = meta.settings,
            recentAnalytics = meta.analytics.take(100),
            analyticsSummary = summary,
            tutorialCategoryFilter = filters.tutorialCategory,
            toolCategoryFilter = filters.toolCategory,
            selectedToolId = filters.selectedToolId,
            downloadCategoryFilter = filters.downloadCategory,
            searchQuery = filters.searchQuery,
            debouncedQuery = filters.debouncedQuery,
            adminUnlocked = filters.adminUnlocked || !meta.siteConfig.adminPinEnabled,
            statusMessage = filters.statusMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    private fun computeAnalyticsSummary(
        events: List<AnalyticsEventEntity>,
        tutorials: List<TutorialEntity>,
        tools: List<ToolEntity>,
        quizAttempts: List<QuizAttemptEntity>,
        downloads: List<DownloadRecordEntity>
    ): AnalyticsSummary {
        val screenViews = events.count { it.eventType == "SCREEN_VIEW" }
        val tutEvents = events.filter { it.eventType == "TUTORIAL_VIEW" }
        val toolEvents = events.filter { it.eventType == "TOOL_VIEW" }
        val lessonCompletes = events.count { it.eventType == "LESSON_COMPLETE" }
        val completedDownloads = downloads.count { it.status == "COMPLETED" }

        val avgQuiz = if (quizAttempts.isEmpty()) 0 else {
            val totalPct = quizAttempts.sumOf {
                if (it.totalQuestions > 0) (it.score * 100) / it.totalQuestions else 0
            }
            totalPct / quizAttempts.size
        }

        val tutorialNames = tutorials.associate { it.id to it.shortTitle }
        val topTutorials = tutEvents
            .groupingBy { it.targetId }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (id, count) -> (tutorialNames[id] ?: id) to count }

        val toolNames = tools.associate { it.id to it.name }
        val topTools = toolEvents
            .groupingBy { it.targetId }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (id, count) -> (toolNames[id] ?: id) to count }

        val eventsByCat = listOf(
            "Screens" to screenViews,
            "Tutorials" to tutEvents.size,
            "Tools" to toolEvents.size,
            "Lessons" to lessonCompletes,
            "Quizzes" to quizAttempts.size,
            "Downloads" to events.count { it.eventType == "DOWNLOAD_START" }
        )

        return AnalyticsSummary(
            totalEvents = events.size,
            totalScreenViews = screenViews,
            tutorialViewsCount = tutEvents.size,
            lessonCompletionsCount = lessonCompletes,
            toolViewsCount = toolEvents.size,
            downloadsCompletedCount = completedDownloads,
            averageQuizPercent = avgQuiz,
            topTutorials = topTutorials,
            topTools = topTools,
            eventsByCategory = eventsByCat
        )
    }

    fun clearStatusMessage() {
        filterState.update { it.copy(statusMessage = null) }
    }

    fun showStatus(msg: String) {
        filterState.update { it.copy(statusMessage = msg) }
    }

    fun setTutorialFilter(category: String) {
        filterState.update { it.copy(tutorialCategory = category) }
    }

    fun setToolFilter(category: String) {
        filterState.update { it.copy(toolCategory = category) }
    }

    fun selectTool(tool: ToolEntity) {
        filterState.update { it.copy(selectedToolId = tool.id) }
        viewModelScope.launch {
            repository.trackEvent("TOOL_VIEW", tool.id, tool.name)
        }
    }

    fun setDownloadFilter(category: String) {
        filterState.update { it.copy(downloadCategory = category) }
    }

    fun onSearchQueryChanged(query: String) {
        filterState.update { it.copy(searchQuery = query) }
        searchInputFlow.value = query
    }

    fun clearSearch() {
        filterState.update { it.copy(searchQuery = "", debouncedQuery = "") }
        searchInputFlow.value = ""
    }

    fun trackScreen(route: String) {
        viewModelScope.launch {
            repository.trackEvent("SCREEN_VIEW", route, route)
        }
    }

    fun trackTutorialOpened(tutorial: TutorialEntity) {
        viewModelScope.launch {
            repository.trackEvent("TUTORIAL_VIEW", tutorial.id, tutorial.title)
        }
    }

    fun trackCommunityClick(platform: String) {
        viewModelScope.launch {
            repository.trackEvent("COMMUNITY_CLICK", platform, platform)
        }
    }

    // Theme & Settings
    fun cycleTheme() {
        val current = uiState.value.settings.themeMode
        val next = when (current) {
            AppThemeMode.DARK_NEON -> AppThemeMode.HIGH_CONTRAST
            AppThemeMode.HIGH_CONTRAST -> AppThemeMode.LIGHT
            AppThemeMode.LIGHT -> AppThemeMode.DARK_NEON
        }
        viewModelScope.launch {
            repository.setThemeMode(next)
            showStatus("Theme: ${next.label}")
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun setAnalyticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setAnalyticsEnabled(enabled) }
    }

    fun setTtsSpeechRate(rate: Float) {
        viewModelScope.launch { repository.setTtsSpeechRate(rate) }
    }

    fun setLabAuthorizationConfirmed(confirmed: Boolean) {
        viewModelScope.launch { repository.setLabAuthorizationConfirmed(confirmed) }
    }

    fun clearLearningHistory() {
        viewModelScope.launch {
            repository.clearLearningHistory()
            showStatus("Learning history cleared.")
        }
    }

    // Lesson interactions
    fun markLessonCompleted(lesson: LessonEntity, completed: Boolean) {
        viewModelScope.launch {
            repository.saveLessonProgress(lesson.id, lesson.tutorialId, completed)
        }
    }

    fun toggleBookmark(targetType: String, targetId: String, title: String) {
        val exists = uiState.value.bookmarks.any { it.targetType == targetType && it.targetId == targetId }
        viewModelScope.launch {
            repository.toggleBookmark(targetType, targetId, title, exists)
            showStatus(if (exists) "Removed from bookmarks" else "Saved to bookmarks")
        }
    }

    fun saveNote(tutorialId: String, lessonId: String, content: String) {
        viewModelScope.launch {
            repository.saveNote(tutorialId, lessonId, content)
            showStatus("Note saved locally.")
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch { repository.deleteNote(noteId) }
    }

    fun submitQuiz(tutorialId: String, score: Int, total: Int) {
        viewModelScope.launch {
            repository.recordQuizAttempt(tutorialId, score, total)
        }
    }

    // Downloads
    fun startDownload(resource: CatalogResourceEntity) {
        val result = repository.startDownload(resource)
        result.onFailure { err ->
            showStatus(err.message ?: "Unable to start download")
        }
    }

    fun cancelDownload(resourceId: String) {
        repository.cancelDownload(resourceId)
    }

    fun retryDownload(record: DownloadRecordEntity) {
        viewModelScope.launch {
            val res = repository.retryDownload(record)
            res.onFailure { showStatus(it.message ?: "Retry failed") }
        }
    }

    fun deleteDownload(record: DownloadRecordEntity) {
        viewModelScope.launch {
            repository.deleteDownload(record)
            showStatus("Deleted ${record.fileName}")
        }
    }

    fun clearAllDownloads() {
        viewModelScope.launch {
            repository.clearAllDownloads()
            showStatus("Cleared all managed downloads.")
        }
    }

    fun readDownloadPreview(record: DownloadRecordEntity): String? =
        repository.readDownloadedPreviewText(record)

    fun buildOpenIntent(record: DownloadRecordEntity) = repository.buildOpenIntent(record)
    fun buildShareIntent(record: DownloadRecordEntity) = repository.buildShareIntent(record)
    fun getDownloadsFolderPath(): String = repository.downloadsDir.absolutePath

    // Admin Panel Actions
    fun verifyAdminPin(pin: String): Boolean {
        val expected = uiState.value.siteConfig.adminPinCode
        val ok = pin == expected
        if (ok) {
            filterState.update { it.copy(adminUnlocked = true) }
        } else {
            showStatus("Incorrect Admin PIN.")
        }
        return ok
    }

    fun lockAdminPanel() {
        filterState.update { it.copy(adminUnlocked = false) }
    }

    fun saveTutorial(tutorial: TutorialEntity) {
        viewModelScope.launch {
            repository.saveTutorial(tutorial)
            showStatus("Tutorial saved: ${tutorial.shortTitle}")
        }
    }

    fun deleteTutorial(tutorialId: String) {
        viewModelScope.launch {
            repository.deleteTutorial(tutorialId)
            showStatus("Tutorial deleted.")
        }
    }

    fun saveLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.saveLesson(lesson)
            showStatus("Lesson saved.")
        }
    }

    fun deleteLesson(lessonId: String) {
        viewModelScope.launch { repository.deleteLesson(lessonId) }
    }

    fun saveQuizQuestion(question: QuizQuestionEntity) {
        viewModelScope.launch {
            repository.saveQuizQuestion(question)
            showStatus("Quiz question saved.")
        }
    }

    fun deleteQuizQuestion(questionId: String) {
        viewModelScope.launch { repository.deleteQuizQuestion(questionId) }
    }

    fun saveTool(tool: ToolEntity) {
        viewModelScope.launch {
            repository.saveTool(tool)
            showStatus("Tool saved: ${tool.name}")
        }
    }

    fun deleteTool(toolId: String) {
        viewModelScope.launch {
            repository.deleteTool(toolId)
            showStatus("Tool deleted.")
        }
    }

    fun saveCatalogResource(resource: CatalogResourceEntity) {
        viewModelScope.launch {
            repository.saveCatalogResource(resource)
            showStatus("Resource saved: ${resource.title}")
        }
    }

    fun deleteCatalogResource(resourceId: String) {
        viewModelScope.launch {
            repository.deleteCatalogResource(resourceId)
            showStatus("Resource deleted.")
        }
    }

    fun saveSiteConfig(config: SiteConfigEntity) {
        viewModelScope.launch {
            repository.saveSiteConfig(config)
            showStatus("Site & community configuration saved.")
        }
    }

    fun clearAnalytics() {
        viewModelScope.launch {
            repository.clearAnalytics()
            showStatus("Analytics history cleared.")
        }
    }

    fun resetCatalogToDefaults() {
        viewModelScope.launch {
            repository.resetCatalogToDefaults()
            showStatus("Catalog reset to default starter content.")
        }
    }

    suspend fun exportCatalogJson(): String = repository.exportCatalogJson()

    fun syncRemoteCatalog(url: String) {
        viewModelScope.launch {
            val result = repository.syncFromRemoteCatalogUrl(url)
            result.onSuccess { count ->
                showStatus("Synced $count items from remote catalog.")
            }.onFailure { err ->
                showStatus("Sync failed: ${err.localizedMessage ?: "Network error"}")
            }
        }
    }

    class Factory(private val repository: DarkTerminalRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}

private data class CoreLearningBundle(
    val tutorials: List<TutorialEntity>,
    val lessons: List<LessonEntity>,
    val quizQuestions: List<QuizQuestionEntity>,
    val quizAttempts: List<QuizAttemptEntity>,
    val tools: List<ToolEntity>
)

private data class SecondaryBundle(
    val topics: List<CyberTopicEntity>,
    val resources: List<CatalogResourceEntity>,
    val downloads: List<DownloadRecordEntity>,
    val progress: List<LessonProgressEntity>,
    val bookmarks: List<BookmarkEntity>
)

private data class MetaBundle(
    val notes: List<NoteEntity>,
    val siteConfig: SiteConfigEntity,
    val settings: AppSettings,
    val analytics: List<AnalyticsEventEntity>
)
