package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TutorialEntity::class,
        LessonEntity::class,
        QuizQuestionEntity::class,
        ToolEntity::class,
        CyberTopicEntity::class,
        CatalogResourceEntity::class,
        DownloadRecordEntity::class,
        LessonProgressEntity::class,
        BookmarkEntity::class,
        NoteEntity::class,
        QuizAttemptEntity::class,
        SiteConfigEntity::class,
        AnalyticsEventEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DarkTerminalDatabase : RoomDatabase() {
    abstract fun tutorialDao(): TutorialDao
    abstract fun lessonDao(): LessonDao
    abstract fun quizDao(): QuizDao
    abstract fun toolDao(): ToolDao
    abstract fun cyberTopicDao(): CyberTopicDao
    abstract fun catalogResourceDao(): CatalogResourceDao
    abstract fun downloadRecordDao(): DownloadRecordDao
    abstract fun userLearningDao(): UserLearningDao
    abstract fun siteConfigDao(): SiteConfigDao
    abstract fun analyticsDao(): AnalyticsDao

    companion object {
        @Volatile
        private var INSTANCE: DarkTerminalDatabase? = null

        fun getInstance(context: Context): DarkTerminalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DarkTerminalDatabase::class.java,
                    "dark_terminal.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
