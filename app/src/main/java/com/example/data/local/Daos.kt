package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TutorialDao {
    @Query("SELECT * FROM tutorials ORDER BY sortOrder ASC, updatedAt DESC")
    fun observeAllTutorials(): Flow<List<TutorialEntity>>

    @Query("SELECT * FROM tutorials WHERE id = :id LIMIT 1")
    fun observeTutorialById(id: String): Flow<TutorialEntity?>

    @Query("SELECT COUNT(*) FROM tutorials")
    suspend fun countTutorials(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<TutorialEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: TutorialEntity)

    @Query("DELETE FROM tutorials WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM tutorials")
    suspend fun deleteAll()
}

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons ORDER BY tutorialId ASC, orderIndex ASC")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE tutorialId = :tutorialId ORDER BY orderIndex ASC")
    fun observeLessonsForTutorial(tutorialId: String): Flow<List<LessonEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LessonEntity)

    @Query("DELETE FROM lessons WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM lessons WHERE tutorialId = :tutorialId")
    suspend fun deleteByTutorialId(tutorialId: String)

    @Query("DELETE FROM lessons")
    suspend fun deleteAll()
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quiz_questions")
    fun observeAllQuestions(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions WHERE tutorialId = :tutorialId")
    fun observeQuestionsForTutorial(tutorialId: String): Flow<List<QuizQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<QuizQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: QuizQuestionEntity)

    @Query("DELETE FROM quiz_questions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM quiz_questions")
    suspend fun deleteAll()

    @Query("SELECT * FROM quiz_attempts ORDER BY attemptedAt DESC")
    fun observeAllAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: QuizAttemptEntity)

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearAttempts()
}

@Dao
interface ToolDao {
    @Query("SELECT * FROM tools ORDER BY sortOrder ASC, name ASC")
    fun observeAllTools(): Flow<List<ToolEntity>>

    @Query("SELECT COUNT(*) FROM tools")
    suspend fun countTools(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ToolEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ToolEntity)

    @Query("DELETE FROM tools WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM tools")
    suspend fun deleteAll()
}

@Dao
interface CyberTopicDao {
    @Query("SELECT * FROM cyber_topics ORDER BY sortOrder ASC")
    fun observeAllTopics(): Flow<List<CyberTopicEntity>>

    @Query("SELECT COUNT(*) FROM cyber_topics")
    suspend fun countTopics(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CyberTopicEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CyberTopicEntity)

    @Query("DELETE FROM cyber_topics")
    suspend fun deleteAll()
}

@Dao
interface CatalogResourceDao {
    @Query("SELECT * FROM catalog_resources ORDER BY category ASC, title ASC")
    fun observeAllResources(): Flow<List<CatalogResourceEntity>>

    @Query("SELECT COUNT(*) FROM catalog_resources")
    suspend fun countResources(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CatalogResourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CatalogResourceEntity)

    @Query("DELETE FROM catalog_resources WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM catalog_resources")
    suspend fun deleteAll()
}

@Dao
interface DownloadRecordDao {
    @Query("SELECT * FROM download_records ORDER BY updatedAt DESC")
    fun observeAllDownloads(): Flow<List<DownloadRecordEntity>>

    @Query("SELECT * FROM download_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DownloadRecordEntity?

    @Query("SELECT * FROM download_records WHERE resourceId = :resourceId LIMIT 1")
    suspend fun getByResourceId(resourceId: String): DownloadRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: DownloadRecordEntity)

    @Query("DELETE FROM download_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM download_records")
    suspend fun deleteAll()
}

@Dao
interface UserLearningDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeAllProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: LessonProgressEntity)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearProgress()

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE targetType = :type AND targetId = :id")
    suspend fun deleteBookmark(type: String, id: String)

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("SELECT * FROM notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: String)

    @Query("DELETE FROM notes")
    suspend fun clearNotes()
}

@Dao
interface SiteConfigDao {
    @Query("SELECT * FROM site_config WHERE id = 1 LIMIT 1")
    fun observeConfig(): Flow<SiteConfigEntity?>

    @Query("SELECT * FROM site_config WHERE id = 1 LIMIT 1")
    suspend fun getConfig(): SiteConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: SiteConfigEntity)
}

@Dao
interface AnalyticsDao {
    @Query("SELECT * FROM analytics_events ORDER BY timestamp DESC LIMIT 250")
    fun observeRecentEvents(): Flow<List<AnalyticsEventEntity>>

    @Query("SELECT * FROM analytics_events ORDER BY timestamp DESC")
    fun observeAllEvents(): Flow<List<AnalyticsEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: AnalyticsEventEntity)

    @Query("DELETE FROM analytics_events")
    suspend fun clearEvents()
}
