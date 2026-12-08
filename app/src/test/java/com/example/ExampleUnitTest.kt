package com.example

import com.example.config.AppConfigDefaults
import com.example.data.local.*
import com.example.ui.MainUiState
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun seed_data_provides_complete_tutorials_lessons_tools_and_cyber_topics() {
        val tutorials = SeedData.tutorials()
        val lessons = SeedData.lessons()
        val quizzes = SeedData.quizQuestions()
        val tools = SeedData.tools()
        val topics = SeedData.cyberTopics()
        val resources = SeedData.catalogResources()

        assertTrue(tutorials.size >= 6)
        tutorials.forEach { tut ->
            assertTrue("Tutorial ${tut.id} must have lessons", lessons.any { it.tutorialId == tut.id })
            assertTrue("Tutorial ${tut.id} must have quiz", quizzes.any { it.tutorialId == tut.id })
        }
        assertTrue(tools.size >= 12)
        assertEquals(5, topics.size)
        assertTrue(resources.all { AppConfigDefaults.isValidHttpsUrl(it.httpsUrl) })
    }

    @Test
    fun ui_state_filters_and_search_work_accurately() {
        val state = MainUiState(
            isLoading = false,
            tutorials = SeedData.tutorials(),
            lessons = SeedData.lessons(),
            tools = SeedData.tools(),
            cyberTopics = SeedData.cyberTopics(),
            catalogResources = SeedData.catalogResources(),
            tutorialCategoryFilter = "Networking",
            toolCategoryFilter = "Scanning",
            debouncedQuery = "nmap"
        )

        assertTrue(state.filteredTutorials.isNotEmpty())
        assertTrue(state.filteredTutorials.all { it.category == "Networking" })
        assertTrue(state.filteredTools.isNotEmpty())
        assertTrue(state.filteredTools.all { it.category == "Scanning" })
        assertTrue(state.searchResults.tools.any { it.id == "nmap" })
        assertTrue(state.searchResults.tutorials.any { it.id == "nmap_scanning" })
    }

    @Test
    fun completion_percent_calculates_truthfully() {
        val state = MainUiState(
            isLoading = false,
            tutorials = SeedData.tutorials(),
            lessons = SeedData.lessons(),
            lessonProgress = listOf(
                LessonProgressEntity(lessonId = "tb_1", tutorialId = "termux_basics", isCompleted = true),
                LessonProgressEntity(lessonId = "tb_2", tutorialId = "termux_basics", isCompleted = false)
            )
        )
        // Termux basics has 3 seeded lessons -> 1/3 = 33%
        assertEquals(33, state.tutorialCompletionPercent("termux_basics"))
        assertEquals(0, state.tutorialCompletionPercent("nmap_scanning"))
    }

    @Test
    fun config_validation_blocks_unsafe_urls_and_invalid_emails() {
        assertFalse(AppConfigDefaults.isValidHttpsUrl(""))
        assertFalse(AppConfigDefaults.isValidHttpsUrl("http://insecure.example.com"))
        assertTrue(AppConfigDefaults.isValidHttpsUrl("https://docs.metasploit.com/"))
        assertFalse(AppConfigDefaults.isValidEmail("not-an-email"))
        assertTrue(AppConfigDefaults.isValidEmail("team@example.org"))
    }
}
