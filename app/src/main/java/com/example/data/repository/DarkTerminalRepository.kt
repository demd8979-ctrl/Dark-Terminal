package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.config.AppConfigDefaults
import com.example.data.local.*
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class CatalogBackupPayload(
    val tutorials: List<TutorialBackup> = emptyList(),
    val tools: List<ToolBackup> = emptyList(),
    val resources: List<ResourceBackup> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TutorialBackup(
    val id: String,
    val title: String,
    val shortTitle: String,
    val category: String,
    val description: String,
    val synopsis: String,
    val difficulty: String,
    val durationMinutes: Int,
    val artworkKey: String = "termux",
    val isFeatured: Boolean = false,
    val videoUrl: String = "",
    val learningOutcomesPipe: String = ""
)

@JsonClass(generateAdapter = true)
data class ToolBackup(
    val id: String,
    val name: String,
    val category: String,
    val shortDescription: String,
    val purpose: String,
    val authorizedUse: String,
    val supportedPlatforms: String,
    val prerequisites: String,
    val androidLimitations: String,
    val officialDocsUrl: String,
    val iconKey: String = "nmap",
    val isPopular: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ResourceBackup(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val httpsUrl: String,
    val fileName: String,
    val mimeType: String = "text/markdown",
    val expectedSizeLabel: String = "",
    val sha256: String = "",
    val publisher: String = ""
)

class DarkTerminalRepository(
    private val context: Context,
    private val db: DarkTerminalDatabase,
    private val settingsStore: SettingsDataStore,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
) {
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeDownloadJobs = ConcurrentHashMap<String, Job>()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val backupAdapter = moshi.adapter(CatalogBackupPayload::class.java).indent("  ")

    val downloadsDir: File
        get() = File(context.filesDir, "downloads").apply { if (!exists()) mkdirs() }

    val exportsDir: File
        get() = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }

    // Reactive Flows
    val tutorials: Flow<List<TutorialEntity>> = db.tutorialDao().observeAllTutorials()
    val lessons: Flow<List<LessonEntity>> = db.lessonDao().observeAllLessons()
    val quizQuestions: Flow<List<QuizQuestionEntity>> = db.quizDao().observeAllQuestions()
    val quizAttempts: Flow<List<QuizAttemptEntity>> = db.quizDao().observeAllAttempts()
    val tools: Flow<List<ToolEntity>> = db.toolDao().observeAllTools()
    val cyberTopics: Flow<List<CyberTopicEntity>> = db.cyberTopicDao().observeAllTopics()
    val catalogResources: Flow<List<CatalogResourceEntity>> = db.catalogResourceDao().observeAllResources()
    val downloads: Flow<List<DownloadRecordEntity>> = db.downloadRecordDao().observeAllDownloads()
    val lessonProgress: Flow<List<LessonProgressEntity>> = db.userLearningDao().observeAllProgress()
    val bookmarks: Flow<List<BookmarkEntity>> = db.userLearningDao().observeBookmarks()
    val notes: Flow<List<NoteEntity>> = db.userLearningDao().observeNotes()
    val siteConfig: Flow<SiteConfigEntity> = db.siteConfigDao().observeConfig()
        .map { it ?: SeedData.defaultSiteConfig() }
    val recentAnalytics: Flow<List<AnalyticsEventEntity>> = db.analyticsDao().observeRecentEvents()
    val allAnalytics: Flow<List<AnalyticsEventEntity>> = db.analyticsDao().observeAllEvents()
    val settings: Flow<AppSettings> = settingsStore.settingsFlow

    fun observeTutorial(tutorialId: String): Flow<TutorialEntity?> =
        db.tutorialDao().observeTutorialById(tutorialId)

    fun observeLessonsForTutorial(tutorialId: String): Flow<List<LessonEntity>> =
        db.lessonDao().observeLessonsForTutorial(tutorialId)

    fun observeQuizForTutorial(tutorialId: String): Flow<List<QuizQuestionEntity>> =
        db.quizDao().observeQuestionsForTutorial(tutorialId)

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (db.tutorialDao().countTutorials() == 0) {
            db.tutorialDao().upsertAll(SeedData.tutorials())
            db.lessonDao().upsertAll(SeedData.lessons())
            db.quizDao().upsertAll(SeedData.quizQuestions())
        }
        if (db.toolDao().countTools() == 0) {
            db.toolDao().upsertAll(SeedData.tools())
        }
        if (db.cyberTopicDao().countTopics() == 0) {
            db.cyberTopicDao().upsertAll(SeedData.cyberTopics())
        }
        if (db.catalogResourceDao().countResources() == 0) {
            db.catalogResourceDao().upsertAll(SeedData.catalogResources())
        }
        if (db.siteConfigDao().getConfig() == null) {
            db.siteConfigDao().upsert(SeedData.defaultSiteConfig())
        }
    }

    // Analytics Tracking (Real user events only)
    suspend fun trackEvent(
        eventType: String,
        targetId: String,
        targetLabel: String,
        metadata: String = ""
    ) {
        val currentSettings = settingsStore.settingsFlow.first()
        if (!currentSettings.analyticsEnabled) return
        withContext(Dispatchers.IO) {
            db.analyticsDao().insertEvent(
                AnalyticsEventEntity(
                    eventType = eventType,
                    targetId = targetId,
                    targetLabel = targetLabel,
                    metadata = metadata,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun clearAnalytics() = withContext(Dispatchers.IO) {
        db.analyticsDao().clearEvents()
    }

    // Settings mutations
    suspend fun setThemeMode(mode: AppThemeMode) = settingsStore.setThemeMode(mode)
    suspend fun setNotificationsEnabled(enabled: Boolean) = settingsStore.setNotificationsEnabled(enabled)
    suspend fun setAnalyticsEnabled(enabled: Boolean) = settingsStore.setAnalyticsEnabled(enabled)
    suspend fun setTtsSpeechRate(rate: Float) = settingsStore.setTtsSpeechRate(rate)
    suspend fun setLabAuthorizationConfirmed(confirmed: Boolean) =
        settingsStore.setLabAuthorizationConfirmed(confirmed)

    // Learning progress, bookmarks, notes, quizzes
    suspend fun saveLessonProgress(
        lessonId: String,
        tutorialId: String,
        isCompleted: Boolean,
        scrollIndex: Int = 0
    ) = withContext(Dispatchers.IO) {
        db.userLearningDao().upsertProgress(
            LessonProgressEntity(
                lessonId = lessonId,
                tutorialId = tutorialId,
                isCompleted = isCompleted,
                lastScrollIndex = scrollIndex,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (isCompleted) {
            trackEvent("LESSON_COMPLETE", lessonId, tutorialId)
        }
    }

    suspend fun toggleBookmark(targetType: String, targetId: String, title: String, currentlyBookmarked: Boolean) =
        withContext(Dispatchers.IO) {
            if (currentlyBookmarked) {
                db.userLearningDao().deleteBookmark(targetType, targetId)
            } else {
                db.userLearningDao().insertBookmark(
                    BookmarkEntity(targetType = targetType, targetId = targetId, title = title)
                )
            }
        }

    suspend fun saveNote(tutorialId: String, lessonId: String, content: String, existingId: String? = null) =
        withContext(Dispatchers.IO) {
            val trimmed = content.trim()
            if (trimmed.isEmpty()) return@withContext
            val id = existingId ?: "${tutorialId}_${lessonId}_${UUID.randomUUID().toString().take(6)}"
            db.userLearningDao().upsertNote(
                NoteEntity(
                    id = id,
                    tutorialId = tutorialId,
                    lessonId = lessonId,
                    content = trimmed,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

    suspend fun deleteNote(noteId: String) = withContext(Dispatchers.IO) {
        db.userLearningDao().deleteNoteById(noteId)
    }

    suspend fun recordQuizAttempt(tutorialId: String, score: Int, total: Int) = withContext(Dispatchers.IO) {
        db.quizDao().insertAttempt(
            QuizAttemptEntity(
                tutorialId = tutorialId,
                score = score,
                totalQuestions = total
            )
        )
        trackEvent("QUIZ_SUBMIT", tutorialId, "$score/$total")
    }

    suspend fun clearLearningHistory() = withContext(Dispatchers.IO) {
        db.userLearningDao().clearProgress()
        db.userLearningDao().clearBookmarks()
        db.userLearningDao().clearNotes()
        db.quizDao().clearAttempts()
    }

    // Real HTTPS Downloads via OkHttp + Scoped Storage + SHA-256 verification
    fun startDownload(resource: CatalogResourceEntity): Result<String> {
        if (!AppConfigDefaults.isValidHttpsUrl(resource.httpsUrl)) {
            return Result.failure(IllegalArgumentException("Invalid or non-HTTPS resource URL."))
        }
        val safeFileName = sanitizeFileName(resource.fileName)
        if (safeFileName.endsWith(".apk", ignoreCase = true) ||
            safeFileName.endsWith(".dex", ignoreCase = true) ||
            safeFileName.endsWith(".jar", ignoreCase = true) ||
            safeFileName.endsWith(".so", ignoreCase = true)
        ) {
            return Result.failure(SecurityException("Executable binaries cannot be downloaded directly."))
        }

        // Prevent duplicate concurrent download for same resource
        if (activeDownloadJobs.containsKey(resource.id)) {
            return Result.failure(IllegalStateException("Download is already in progress."))
        }

        val recordId = "dl_${resource.id}"
        val targetFile = File(downloadsDir, safeFileName)

        val job = repoScope.launch {
            val now = System.currentTimeMillis()
            db.downloadRecordDao().upsert(
                DownloadRecordEntity(
                    id = recordId,
                    resourceId = resource.id,
                    fileName = safeFileName,
                    category = resource.category,
                    mimeType = resource.mimeType,
                    localPath = targetFile.absolutePath,
                    totalBytes = 0L,
                    downloadedBytes = 0L,
                    status = "QUEUED",
                    sha256 = resource.sha256,
                    publisher = resource.publisher,
                    createdAt = now,
                    updatedAt = now
                )
            )
            trackEvent("DOWNLOAD_START", resource.id, safeFileName)

            try {
                val request = Request.Builder().url(resource.httpsUrl).build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code}: ${response.message}")
                    }
                    val body = response.body ?: throw IllegalStateException("Empty response body")
                    val contentLength = body.contentLength()
                    val digest = MessageDigest.getInstance("SHA-256")
                    var totalRead = 0L
                    var lastReportTime = 0L

                    body.byteStream().use { input ->
                        FileOutputStream(targetFile).use { output ->
                            val buffer = ByteArray(8192)
                            while (true) {
                                currentCoroutineContext().ensureActive()
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                digest.update(buffer, 0, read)
                                totalRead += read

                                val t = System.currentTimeMillis()
                                if (t - lastReportTime >= 150L) {
                                    lastReportTime = t
                                    db.downloadRecordDao().upsert(
                                        DownloadRecordEntity(
                                            id = recordId,
                                            resourceId = resource.id,
                                            fileName = safeFileName,
                                            category = resource.category,
                                            mimeType = resource.mimeType,
                                            localPath = targetFile.absolutePath,
                                            totalBytes = contentLength,
                                            downloadedBytes = totalRead,
                                            status = "DOWNLOADING",
                                            sha256 = resource.sha256,
                                            publisher = resource.publisher,
                                            createdAt = now,
                                            updatedAt = t
                                        )
                                    )
                                }
                            }
                            output.flush()
                        }
                    }

                    val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }
                    if (resource.sha256.isNotBlank() &&
                        !resource.sha256.equals(actualSha256, ignoreCase = true)
                    ) {
                        targetFile.delete()
                        throw SecurityException("SHA-256 checksum mismatch. File discarded.")
                    }

                    db.downloadRecordDao().upsert(
                        DownloadRecordEntity(
                            id = recordId,
                            resourceId = resource.id,
                            fileName = safeFileName,
                            category = resource.category,
                            mimeType = resource.mimeType,
                            localPath = targetFile.absolutePath,
                            totalBytes = if (contentLength > 0) contentLength else totalRead,
                            downloadedBytes = totalRead,
                            status = "COMPLETED",
                            sha256 = actualSha256,
                            publisher = resource.publisher,
                            createdAt = now,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    trackEvent("DOWNLOAD_COMPLETE", resource.id, safeFileName)
                }
            } catch (ce: CancellationException) {
                targetFile.delete()
                db.downloadRecordDao().upsert(
                    DownloadRecordEntity(
                        id = recordId,
                        resourceId = resource.id,
                        fileName = safeFileName,
                        category = resource.category,
                        mimeType = resource.mimeType,
                        localPath = targetFile.absolutePath,
                        totalBytes = 0L,
                        downloadedBytes = 0L,
                        status = "CANCELLED",
                        sha256 = resource.sha256,
                        publisher = resource.publisher,
                        errorMessage = "Cancelled by user",
                        createdAt = now,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                targetFile.delete()
                db.downloadRecordDao().upsert(
                    DownloadRecordEntity(
                        id = recordId,
                        resourceId = resource.id,
                        fileName = safeFileName,
                        category = resource.category,
                        mimeType = resource.mimeType,
                        localPath = targetFile.absolutePath,
                        totalBytes = 0L,
                        downloadedBytes = 0L,
                        status = "FAILED",
                        sha256 = resource.sha256,
                        publisher = resource.publisher,
                        errorMessage = e.localizedMessage ?: "Download failed",
                        createdAt = now,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } finally {
                activeDownloadJobs.remove(resource.id)
            }
        }
        activeDownloadJobs[resource.id] = job
        return Result.success(recordId)
    }

    fun cancelDownload(resourceId: String) {
        activeDownloadJobs[resourceId]?.cancel()
    }

    suspend fun retryDownload(record: DownloadRecordEntity): Result<String> {
        val resources = db.catalogResourceDao().observeAllResources().first()
        val match = resources.firstOrNull { it.id == record.resourceId }
            ?: return Result.failure(IllegalStateException("Original catalog resource not found."))
        return startDownload(match)
    }

    suspend fun deleteDownload(record: DownloadRecordEntity) = withContext(Dispatchers.IO) {
        activeDownloadJobs[record.resourceId]?.cancel()
        runCatching { File(record.localPath).delete() }
        db.downloadRecordDao().deleteById(record.id)
    }

    suspend fun clearAllDownloads() = withContext(Dispatchers.IO) {
        activeDownloadJobs.values.forEach { it.cancel() }
        activeDownloadJobs.clear()
        downloadsDir.listFiles()?.forEach { it.delete() }
        db.downloadRecordDao().deleteAll()
    }

    fun getFileContentUri(record: DownloadRecordEntity): Uri? {
        val file = File(record.localPath)
        if (!file.exists()) return null
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun readDownloadedPreviewText(record: DownloadRecordEntity, maxChars: Int = 8000): String? {
        val file = File(record.localPath)
        if (!file.exists() || !file.canRead()) return null
        return runCatching {
            file.bufferedReader().use { reader ->
                val buf = CharArray(maxChars)
                val read = reader.read(buf)
                if (read <= 0) "" else String(buf, 0, read)
            }
        }.getOrNull()
    }

    // Admin CRUD Operations
    suspend fun saveTutorial(tutorial: TutorialEntity) = withContext(Dispatchers.IO) {
        db.tutorialDao().upsert(tutorial.copy(updatedAt = System.currentTimeMillis()))
        trackEvent("ADMIN_UPDATE", tutorial.id, "Saved tutorial: ${tutorial.title}")
    }

    suspend fun deleteTutorial(tutorialId: String) = withContext(Dispatchers.IO) {
        db.lessonDao().deleteByTutorialId(tutorialId)
        db.tutorialDao().deleteById(tutorialId)
        trackEvent("ADMIN_UPDATE", tutorialId, "Deleted tutorial")
    }

    suspend fun saveLesson(lesson: LessonEntity) = withContext(Dispatchers.IO) {
        db.lessonDao().upsert(lesson)
        trackEvent("ADMIN_UPDATE", lesson.id, "Saved lesson: ${lesson.title}")
    }

    suspend fun deleteLesson(lessonId: String) = withContext(Dispatchers.IO) {
        db.lessonDao().deleteById(lessonId)
    }

    suspend fun saveQuizQuestion(question: QuizQuestionEntity) = withContext(Dispatchers.IO) {
        db.quizDao().upsert(question)
    }

    suspend fun deleteQuizQuestion(questionId: String) = withContext(Dispatchers.IO) {
        db.quizDao().deleteById(questionId)
    }

    suspend fun saveTool(tool: ToolEntity) = withContext(Dispatchers.IO) {
        db.toolDao().upsert(tool)
        trackEvent("ADMIN_UPDATE", tool.id, "Saved tool: ${tool.name}")
    }

    suspend fun deleteTool(toolId: String) = withContext(Dispatchers.IO) {
        db.toolDao().deleteById(toolId)
        trackEvent("ADMIN_UPDATE", toolId, "Deleted tool")
    }

    suspend fun saveCatalogResource(resource: CatalogResourceEntity) = withContext(Dispatchers.IO) {
        db.catalogResourceDao().upsert(resource)
        trackEvent("ADMIN_UPDATE", resource.id, "Saved resource: ${resource.title}")
    }

    suspend fun deleteCatalogResource(resourceId: String) = withContext(Dispatchers.IO) {
        db.catalogResourceDao().deleteById(resourceId)
        trackEvent("ADMIN_UPDATE", resourceId, "Deleted resource")
    }

    suspend fun saveSiteConfig(config: SiteConfigEntity) = withContext(Dispatchers.IO) {
        db.siteConfigDao().upsert(config.copy(id = 1, updatedAt = System.currentTimeMillis()))
        trackEvent("ADMIN_UPDATE", "site_config", "Updated site & community configuration")
    }

    suspend fun resetCatalogToDefaults() = withContext(Dispatchers.IO) {
        db.tutorialDao().deleteAll()
        db.lessonDao().deleteAll()
        db.quizDao().deleteAll()
        db.toolDao().deleteAll()
        db.cyberTopicDao().deleteAll()
        db.catalogResourceDao().deleteAll()
        db.tutorialDao().upsertAll(SeedData.tutorials())
        db.lessonDao().upsertAll(SeedData.lessons())
        db.quizDao().upsertAll(SeedData.quizQuestions())
        db.toolDao().upsertAll(SeedData.tools())
        db.cyberTopicDao().upsertAll(SeedData.cyberTopics())
        db.catalogResourceDao().upsertAll(SeedData.catalogResources())
        trackEvent("ADMIN_UPDATE", "catalog_reset", "Reset catalog to defaults")
    }

    suspend fun exportCatalogJson(): String = withContext(Dispatchers.IO) {
        val payload = CatalogBackupPayload(
            tutorials = db.tutorialDao().observeAllTutorials().first().map {
                TutorialBackup(
                    id = it.id,
                    title = it.title,
                    shortTitle = it.shortTitle,
                    category = it.category,
                    description = it.description,
                    synopsis = it.synopsis,
                    difficulty = it.difficulty,
                    durationMinutes = it.durationMinutes,
                    artworkKey = it.artworkKey,
                    isFeatured = it.isFeatured,
                    videoUrl = it.videoUrl,
                    learningOutcomesPipe = it.learningOutcomesPipe
                )
            },
            tools = db.toolDao().observeAllTools().first().map {
                ToolBackup(
                    id = it.id,
                    name = it.name,
                    category = it.category,
                    shortDescription = it.shortDescription,
                    purpose = it.purpose,
                    authorizedUse = it.authorizedUse,
                    supportedPlatforms = it.supportedPlatforms,
                    prerequisites = it.prerequisites,
                    androidLimitations = it.androidLimitations,
                    officialDocsUrl = it.officialDocsUrl,
                    iconKey = it.iconKey,
                    isPopular = it.isPopular
                )
            },
            resources = db.catalogResourceDao().observeAllResources().first().map {
                ResourceBackup(
                    id = it.id,
                    title = it.title,
                    category = it.category,
                    description = it.description,
                    httpsUrl = it.httpsUrl,
                    fileName = it.fileName,
                    mimeType = it.mimeType,
                    expectedSizeLabel = it.expectedSizeLabel,
                    sha256 = it.sha256,
                    publisher = it.publisher
                )
            }
        )
        backupAdapter.toJson(payload)
    }

    suspend fun syncFromRemoteCatalogUrl(url: String): Result<Int> = withContext(Dispatchers.IO) {
        if (!AppConfigDefaults.isValidHttpsUrl(url)) {
            return@withContext Result.failure(IllegalArgumentException("Remote catalog URL must use HTTPS."))
        }
        runCatching {
            val request = Request.Builder().url(url.trim()).build()
            val json = httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                resp.body?.string() ?: throw IllegalStateException("Empty JSON payload")
            }
            val payload = backupAdapter.fromJson(json)
                ?: throw IllegalStateException("Malformed catalog JSON")
            var count = 0
            if (payload.tutorials.isNotEmpty()) {
                db.tutorialDao().upsertAll(payload.tutorials.mapIndexed { idx, t ->
                    TutorialEntity(
                        id = t.id,
                        title = t.title,
                        shortTitle = t.shortTitle,
                        category = t.category,
                        description = t.description,
                        synopsis = t.synopsis,
                        difficulty = t.difficulty,
                        durationMinutes = t.durationMinutes,
                        artworkKey = t.artworkKey,
                        isFeatured = t.isFeatured,
                        videoUrl = t.videoUrl,
                        learningOutcomesPipe = t.learningOutcomesPipe,
                        sortOrder = idx + 1
                    )
                })
                count += payload.tutorials.size
            }
            if (payload.tools.isNotEmpty()) {
                db.toolDao().upsertAll(payload.tools.mapIndexed { idx, t ->
                    ToolEntity(
                        id = t.id,
                        name = t.name,
                        category = t.category,
                        shortDescription = t.shortDescription,
                        purpose = t.purpose,
                        authorizedUse = t.authorizedUse,
                        supportedPlatforms = t.supportedPlatforms,
                        prerequisites = t.prerequisites,
                        androidLimitations = t.androidLimitations,
                        officialDocsUrl = t.officialDocsUrl,
                        iconKey = t.iconKey,
                        isPopular = t.isPopular,
                        sortOrder = idx + 1
                    )
                })
                count += payload.tools.size
            }
            if (payload.resources.isNotEmpty()) {
                db.catalogResourceDao().upsertAll(payload.resources.map { r ->
                    CatalogResourceEntity(
                        id = r.id,
                        title = r.title,
                        category = r.category,
                        description = r.description,
                        httpsUrl = r.httpsUrl,
                        fileName = r.fileName,
                        mimeType = r.mimeType,
                        expectedSizeLabel = r.expectedSizeLabel,
                        sha256 = r.sha256,
                        publisher = r.publisher
                    )
                })
                count += payload.resources.size
            }
            trackEvent("ADMIN_UPDATE", "remote_sync", "Synced $count catalog items")
            count
        }
    }

    private fun sanitizeFileName(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .trim('_')
            .ifBlank { "resource_${System.currentTimeMillis()}.txt" }
    }

    fun buildOpenIntent(record: DownloadRecordEntity): Intent? {
        val uri = getFileContentUri(record) ?: return null
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, record.mimeType.ifBlank { "text/plain" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildShareIntent(record: DownloadRecordEntity): Intent? {
        val uri = getFileContentUri(record) ?: return null
        return Intent(Intent.ACTION_SEND).apply {
            type = record.mimeType.ifBlank { "application/octet-stream" }
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, record.fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
