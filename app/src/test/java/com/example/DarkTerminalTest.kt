package com.example

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.*
import com.example.data.repository.DarkTerminalRepository
import com.example.ui.MainViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DarkTerminalTest {

    private lateinit var context: Context
    private lateinit var db: DarkTerminalDatabase
    private lateinit var settingsStore: SettingsDataStore
    private lateinit var repository: DarkTerminalRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DarkTerminalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        settingsStore = SettingsDataStore(context)
        repository = DarkTerminalRepository(context, db, settingsStore)
        runBlocking { repository.ensureSeeded() }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun seeded_database_contains_tutorials_tools_and_resources() = runBlocking {
        val tutorials = repository.tutorials.first()
        val tools = repository.tools.first()
        val topics = repository.cyberTopics.first()
        val resources = repository.catalogResources.first()

        assertTrue(tutorials.size >= 6)
        assertTrue(tools.size >= 12)
        assertEquals(5, topics.size)
        assertTrue(resources.isNotEmpty())
    }

    @Test
    fun lesson_progress_notes_bookmarks_and_quiz_persist() = runBlocking {
        repository.saveLessonProgress("tb_1", "termux_basics", true, 0)
        repository.saveNote("termux_basics", "tb_1", "Remember pkg update first")
        repository.toggleBookmark("TUTORIAL", "termux_basics", "Termux Basics", false)
        repository.recordQuizAttempt("termux_basics", 2, 2)

        assertTrue(repository.lessonProgress.first().any { it.lessonId == "tb_1" && it.isCompleted })
        assertTrue(repository.notes.first().any { it.content.contains("pkg update") })
        assertTrue(repository.bookmarks.first().any { it.targetId == "termux_basics" })
        assertEquals(2, repository.quizAttempts.first().first().score)
    }

    @Test
    fun admin_crud_and_realtime_analytics_update_flows() = runBlocking {
        val newTut = TutorialEntity(
            id = "custom_vid_1",
            title = "Custom Video Security Lab",
            shortTitle = "Video Lab",
            category = "Security",
            description = "Added via Admin Panel",
            synopsis = "Full synopsis",
            difficulty = "Beginner",
            durationMinutes = 14,
            artworkKey = "shield",
            isFeatured = true,
            videoUrl = "https://example.org/video.mp4",
            learningOutcomesPipe = "Outcome A|Outcome B"
        )
        repository.saveTutorial(newTut)
        repository.trackEvent("TUTORIAL_VIEW", "custom_vid_1", "Custom Video Security Lab")

        val tutorials = repository.tutorials.first()
        val events = repository.allAnalytics.first()

        assertTrue(tutorials.any { it.id == "custom_vid_1" && it.videoUrl == "https://example.org/video.mp4" })
        assertTrue(events.any { it.eventType == "ADMIN_UPDATE" && it.targetId == "custom_vid_1" })
        assertTrue(events.any { it.eventType == "TUTORIAL_VIEW" && it.targetId == "custom_vid_1" })
    }

    @Test
    fun download_rejects_untrusted_http_or_apk_files() {
        val httpRes = CatalogResourceEntity(
            id = "bad_http",
            title = "Insecure",
            category = "Resources",
            description = "Bad",
            httpsUrl = "http://example.com/file.md",
            fileName = "file.md",
            mimeType = "text/markdown",
            expectedSizeLabel = "1 KB"
        )
        val apkRes = CatalogResourceEntity(
            id = "bad_apk",
            title = "APK",
            category = "Tools",
            description = "Bad",
            httpsUrl = "https://example.com/app.apk",
            fileName = "app.apk",
            mimeType = "application/vnd.android.package-archive",
            expectedSizeLabel = "5 MB"
        )

        assertTrue(repository.startDownload(httpRes).isFailure)
        assertTrue(repository.startDownload(apkRes).isFailure)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DarkTerminalUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun home_renders_and_navigates_bottom_tabs_without_login() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hero_get_started_button").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tools_emblem").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tool_filter_Scanning").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_downloads").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("downloads_open_folder_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_about").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("about_privacy_row").assertIsDisplayed()
    }
}
