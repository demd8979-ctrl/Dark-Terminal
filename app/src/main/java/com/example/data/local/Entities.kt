package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tutorials")
data class TutorialEntity(
    @PrimaryKey val id: String,
    val title: String,
    val shortTitle: String,
    val category: String, // Linux, Security, Networking
    val description: String,
    val synopsis: String,
    val difficulty: String, // Beginner, Intermediate, Advanced
    val durationMinutes: Int,
    val artworkKey: String,
    val isFeatured: Boolean,
    val videoUrl: String = "",
    val learningOutcomesPipe: String, // pipe-delimited list
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val tutorialId: String,
    val orderIndex: Int,
    val title: String,
    val contentMarkdown: String,
    val codeSnippet: String = "",
    val safetyNote: String = "",
    val videoTimestampLabel: String = ""
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey val id: String,
    val tutorialId: String,
    val question: String,
    val optionsPipe: String, // pipe-delimited choices
    val correctIndex: Int,
    val explanation: String
)

@Entity(tableName = "tools")
data class ToolEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // Scanning, Exploitation, Wireless, Web, Password
    val shortDescription: String,
    val purpose: String,
    val authorizedUse: String,
    val supportedPlatforms: String,
    val prerequisites: String,
    val androidLimitations: String,
    val officialDocsUrl: String,
    val iconKey: String,
    val isPopular: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "cyber_topics")
data class CyberTopicEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val summary: String,
    val defensiveChecklistPipe: String,
    val labGuidance: String,
    val iconKey: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "catalog_resources")
data class CatalogResourceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // Tools, Scripts, Resources
    val description: String,
    val httpsUrl: String,
    val fileName: String,
    val mimeType: String,
    val expectedSizeLabel: String,
    val sha256: String = "",
    val publisher: String = ""
)

@Entity(tableName = "download_records")
data class DownloadRecordEntity(
    @PrimaryKey val id: String,
    val resourceId: String,
    val fileName: String,
    val category: String,
    val mimeType: String,
    val localPath: String,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val status: String, // QUEUED, DOWNLOADING, COMPLETED, FAILED, CANCELLED
    val sha256: String = "",
    val publisher: String = "",
    val errorMessage: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val tutorialId: String,
    val isCompleted: Boolean = false,
    val lastScrollIndex: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookmarks", primaryKeys = ["targetType", "targetId"])
data class BookmarkEntity(
    val targetType: String, // TUTORIAL, TOOL, TOPIC
    val targetId: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val tutorialId: String,
    val lessonId: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tutorialId: String,
    val score: Int,
    val totalQuestions: Int,
    val attemptedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "site_config")
data class SiteConfigEntity(
    @PrimaryKey val id: Int = 1,
    val developerName: String,
    val websiteUrl: String,
    val supportEmail: String,
    val telegramUrl: String,
    val discordUrl: String,
    val youtubeUrl: String,
    val facebookUrl: String,
    val communityLandingUrl: String,
    val safetyBannerText: String,
    val remoteCatalogUrl: String,
    val adminPinEnabled: Boolean = false,
    val adminPinCode: String = "2026",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "analytics_events")
data class AnalyticsEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventType: String,
    val targetId: String,
    val targetLabel: String,
    val metadata: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
