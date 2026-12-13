package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_verses")
data class CachedVerseEntity(
    @PrimaryKey val id: String,
    val translationId: String,
    val translationName: String,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val text: String
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val translationId: String,
    val translationName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "verse_highlights")
data class VerseHighlightEntity(
    @PrimaryKey val id: String,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val translationId: String,
    val colorKey: String = "warm_amber",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey val id: String,
    val bookName: String,
    val chapter: Int,
    val translationId: String,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_daily_content")
data class CachedDailyContentEntity(
    @PrimaryKey val cacheKey: String,
    val reference: String,
    val title: String,
    val gospelAuthor: String,
    val scriptureText: String,
    val translationName: String,
    val shortExplanation: String,
    val gospelSummary: String,
    val messageExplanation: String,
    val mainLesson: String,
    val spiritualReflection: String,
    val practicalApplication: String,
    val closingPrayer: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "personal_notes")
data class PersonalNoteEntity(
    @PrimaryKey val id: String,
    val bookName: String,
    val chapter: Int,
    val verse: Int?,
    val title: String,
    val content: String,
    val translationId: String,
    val updatedAt: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)

@Entity(tableName = "saved_ai_answers")
data class SavedAiAnswerEntity(
    @PrimaryKey val id: String,
    val question: String,
    val answer: String,
    val sourceLabel: String,
    val referenceTag: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sync_queue")
data class SyncQueueItemEntity(
    @PrimaryKey val id: String,
    val entityType: String,
    val entityId: String,
    val payloadSummary: String,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncedAt: Long? = null
)

@Dao
interface BibleDao {
    @Query(
        "SELECT * FROM cached_verses WHERE translationId = :translationId AND bookName = :bookName AND chapter = :chapter ORDER BY verse ASC"
    )
    suspend fun getChapterVerses(
        translationId: String,
        bookName: String,
        chapter: Int
    ): List<CachedVerseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<CachedVerseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVersesIgnore(verses: List<CachedVerseEntity>)

    @Query(
        "SELECT * FROM cached_verses WHERE text LIKE '%' || :query || '%' ORDER BY bookName ASC, chapter ASC, verse ASC LIMIT 120"
    )
    suspend fun searchCachedVerses(query: String): List<CachedVerseEntity>

    @Query("SELECT COUNT(DISTINCT (translationId || '_' || bookName || '_' || chapter)) FROM cached_verses")
    fun observeCachedChapterCount(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT (bookName || '_' || chapter)) FROM cached_verses WHERE translationId = :translationId")
    suspend fun countCachedChaptersForTranslation(translationId: String): Int

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE id = :id)")
    suspend fun isBookmarked(id: String): Boolean

    // Verse Highlights
    @Query("SELECT * FROM verse_highlights ORDER BY createdAt DESC")
    fun observeHighlights(): Flow<List<VerseHighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: VerseHighlightEntity)

    @Query("DELETE FROM verse_highlights WHERE id = :id")
    suspend fun deleteHighlightById(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM verse_highlights WHERE id = :id)")
    suspend fun isHighlighted(id: String): Boolean

    @Query("SELECT * FROM reading_history ORDER BY visitedAt DESC LIMIT 30")
    fun observeReadingHistory(): Flow<List<ReadingHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingHistory(history: ReadingHistoryEntity)

    @Query("SELECT * FROM cached_daily_content WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getCachedDailyContent(cacheKey: String): CachedDailyContentEntity?

    @Query("SELECT * FROM cached_daily_content WHERE cacheKey LIKE :prefix || '%' ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatestCachedDailyContent(prefix: String): CachedDailyContentEntity?

    @Query("SELECT * FROM cached_daily_content WHERE cacheKey LIKE 'gospel_%' ORDER BY createdAt DESC LIMIT 12")
    fun observeSavedDailyContent(): Flow<List<CachedDailyContentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedDailyContent(entity: CachedDailyContentEntity)

    // Personal Notes
    @Query("SELECT * FROM personal_notes ORDER BY updatedAt DESC")
    fun observePersonalNotes(): Flow<List<PersonalNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalNote(note: PersonalNoteEntity)

    @Query("DELETE FROM personal_notes WHERE id = :id")
    suspend fun deletePersonalNoteById(id: String)

    @Query("UPDATE personal_notes SET isSynced = 1 WHERE updatedAt <= :untilTimestamp")
    suspend fun markNotesSyncedUntil(untilTimestamp: Long)

    // Saved AI Answers
    @Query("SELECT * FROM saved_ai_answers ORDER BY createdAt DESC")
    fun observeSavedAiAnswers(): Flow<List<SavedAiAnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedAiAnswer(answer: SavedAiAnswerEntity)

    @Query("DELETE FROM saved_ai_answers WHERE id = :id")
    suspend fun deleteSavedAiAnswerById(id: String)

    // Sync Queue
    @Query("SELECT * FROM sync_queue WHERE syncedAt IS NULL ORDER BY updatedAt ASC")
    suspend fun getPendingSyncItems(): List<SyncQueueItemEntity>

    @Query("SELECT COUNT(*) FROM sync_queue WHERE syncedAt IS NULL")
    fun observePendingSyncCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncQueueItem(item: SyncQueueItemEntity)

    @Query("UPDATE sync_queue SET syncedAt = :syncedAt WHERE id IN (:ids)")
    suspend fun markSyncItemsCompleted(ids: List<String>, syncedAt: Long)

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    @Query("DELETE FROM verse_highlights")
    suspend fun clearHighlights()

    @Query("DELETE FROM reading_history")
    suspend fun clearHistory()

    @Query("DELETE FROM cached_verses")
    suspend fun clearCachedVerses()

    @Query("DELETE FROM cached_daily_content")
    suspend fun clearDailyContent()

    @Query("DELETE FROM personal_notes")
    suspend fun clearPersonalNotes()

    @Query("DELETE FROM saved_ai_answers")
    suspend fun clearSavedAiAnswers()

    @Query("DELETE FROM sync_queue")
    suspend fun clearSyncQueue()
}

@Database(
    entities = [
        CachedVerseEntity::class,
        BookmarkEntity::class,
        VerseHighlightEntity::class,
        ReadingHistoryEntity::class,
        CachedDailyContentEntity::class,
        PersonalNoteEntity::class,
        SavedAiAnswerEntity::class,
        SyncQueueItemEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class HolyWordDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao

    companion object {
        @Volatile
        private var INSTANCE: HolyWordDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS personal_notes (
                        id TEXT NOT NULL PRIMARY KEY,
                        bookName TEXT NOT NULL,
                        chapter INTEGER NOT NULL,
                        verse INTEGER,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        translationId TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        isSynced INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS saved_ai_answers (
                        id TEXT NOT NULL PRIMARY KEY,
                        question TEXT NOT NULL,
                        answer TEXT NOT NULL,
                        sourceLabel TEXT NOT NULL,
                        referenceTag TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sync_queue (
                        id TEXT NOT NULL PRIMARY KEY,
                        entityType TEXT NOT NULL,
                        entityId TEXT NOT NULL,
                        payloadSummary TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        syncedAt INTEGER
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS verse_highlights (
                        id TEXT NOT NULL PRIMARY KEY,
                        bookName TEXT NOT NULL,
                        chapter INTEGER NOT NULL,
                        verse INTEGER NOT NULL,
                        text TEXT NOT NULL,
                        translationId TEXT NOT NULL,
                        colorKey TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): HolyWordDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HolyWordDatabase::class.java,
                    "holy_word_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
