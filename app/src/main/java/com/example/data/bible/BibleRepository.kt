package com.example.data.bible

import com.example.data.local.BibleDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedDailyContentEntity
import com.example.data.local.CachedVerseEntity
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.SavedAiAnswerEntity
import com.example.data.local.SyncQueueItemEntity
import com.example.data.local.VerseHighlightEntity
import com.example.data.offline.OfflineBibleKnowledge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

data class BibleVerseItem(
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val translationId: String,
    val translationName: String
)

data class PassageResult(
    val reference: String,
    val verses: List<BibleVerseItem>,
    val combinedText: String,
    val translationName: String,
    val translationNote: String,
    val isFromOfflineCache: Boolean = false
)

class BibleRepository(
    private val apiService: BibleApiService,
    private val dao: BibleDao
) {
    val bookmarksFlow: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val highlightsFlow: Flow<List<VerseHighlightEntity>> = dao.observeHighlights()
    val historyFlow: Flow<List<ReadingHistoryEntity>> = dao.observeReadingHistory()
    val notesFlow: Flow<List<PersonalNoteEntity>> = dao.observePersonalNotes()
    val savedAiAnswersFlow: Flow<List<SavedAiAnswerEntity>> = dao.observeSavedAiAnswers()
    val savedDailyContentFlow: Flow<List<CachedDailyContentEntity>> = dao.observeSavedDailyContent()
    val cachedChapterCountFlow: Flow<Int> = dao.observeCachedChapterCount()
    val pendingSyncCountFlow: Flow<Int> = dao.observePendingSyncCount()

    suspend fun seedStarterOfflineContent() = withContext(Dispatchers.IO) {
        val entities = OfflineBibleKnowledge.starterScriptureVerses.map { v ->
            CachedVerseEntity(
                id = "${v.translationId}_${v.bookName}_${v.chapter}_${v.verse}",
                translationId = v.translationId,
                translationName = v.translationName,
                bookName = v.bookName,
                chapter = v.chapter,
                verse = v.verse,
                text = v.text
            )
        }
        dao.insertVersesIgnore(entities)
    }

    suspend fun getChapter(
        bookName: String,
        chapter: Int,
        translationId: String,
        recordHistory: Boolean = true,
        allowNetwork: Boolean = true
    ): Result<List<BibleVerseItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val cached = dao.getChapterVerses(translationId, bookName, chapter)
            val verses = if (cached.isNotEmpty()) {
                cached.map {
                    BibleVerseItem(
                        bookName = it.bookName,
                        chapter = it.chapter,
                        verse = it.verse,
                        text = it.text,
                        translationId = it.translationId,
                        translationName = it.translationName
                    )
                }
            } else if (allowNetwork) {
                val query = "$bookName $chapter"
                val response = apiService.getPassage(passage = query, translation = translationId)
                val entities = response.verses.map { v ->
                    val cleanText = v.text.replace("\n", " ").trim()
                    CachedVerseEntity(
                        id = "${response.translationId}_${v.bookName}_${v.chapter}_${v.verse}",
                        translationId = response.translationId,
                        translationName = response.translationName,
                        bookName = v.bookName,
                        chapter = v.chapter,
                        verse = v.verse,
                        text = cleanText
                    )
                }
                if (entities.isNotEmpty()) {
                    dao.insertVerses(entities)
                }
                entities.map {
                    BibleVerseItem(
                        bookName = it.bookName,
                        chapter = it.chapter,
                        verse = it.verse,
                        text = it.text,
                        translationId = it.translationId,
                        translationName = it.translationName
                    )
                }
            } else {
                // Offline fallback: check any other locally cached translation or starter pack
                val starter = OfflineBibleKnowledge.getFallbackScriptureForQuery(bookName, chapter)
                if (starter.isNotEmpty()) {
                    starter
                } else {
                    error("Chapter not downloaded yet for offline reading. Connect to Wi-Fi or download this book to read offline.")
                }
            }

            if (recordHistory && verses.isNotEmpty()) {
                val now = System.currentTimeMillis()
                val historyId = "${bookName}_$chapter"
                dao.upsertReadingHistory(
                    ReadingHistoryEntity(
                        id = historyId,
                        bookName = bookName,
                        chapter = chapter,
                        translationId = translationId,
                        visitedAt = now
                    )
                )
                queueSyncItem("HISTORY", historyId, "$bookName $chapter ($translationId)", now)
            }
            verses
        }
    }

    suspend fun getPassage(
        reference: String,
        translationId: String,
        allowNetwork: Boolean = true
    ): Result<PassageResult> = withContext(Dispatchers.IO) {
        runCatching {
            if (allowNetwork) {
                try {
                    val response = apiService.getPassage(passage = reference, translation = translationId)
                    val items = response.verses.map { v ->
                        BibleVerseItem(
                            bookName = v.bookName,
                            chapter = v.chapter,
                            verse = v.verse,
                            text = v.text.replace("\n", " ").trim(),
                            translationId = response.translationId,
                            translationName = response.translationName
                        )
                    }
                    return@runCatching PassageResult(
                        reference = response.reference,
                        verses = items,
                        combinedText = items.joinToString(" ") { "[${it.verse}] ${it.text}" }.ifBlank {
                            response.text.trim()
                        },
                        translationName = response.translationName,
                        translationNote = response.translationNote.orEmpty(),
                        isFromOfflineCache = false
                    )
                } catch (networkErr: Exception) {
                    val offline = findOfflinePassageFallback(reference, translationId)
                    if (offline != null) return@runCatching offline
                    throw networkErr
                }
            } else {
                findOfflinePassageFallback(reference, translationId)
                    ?: error("Passage unavailable offline. Connect to download.")
            }
        }
    }

    private suspend fun findOfflinePassageFallback(
        reference: String,
        translationId: String
    ): PassageResult? {
        val parsed = parseSimpleReference(reference)
        if (parsed != null) {
            val (bookName, chapter, verseRange) = parsed
            val cachedChapter = dao.getChapterVerses(translationId, bookName, chapter)
                .ifEmpty { dao.getChapterVerses("web", bookName, chapter) }
            val matchedCached = if (cachedChapter.isNotEmpty()) {
                cachedChapter.filter { it.verse in verseRange }.ifEmpty { cachedChapter.take(5) }
                    .map {
                        BibleVerseItem(
                            bookName = it.bookName,
                            chapter = it.chapter,
                            verse = it.verse,
                            text = it.text,
                            translationId = it.translationId,
                            translationName = it.translationName
                        )
                    }
            } else {
                OfflineBibleKnowledge.starterScriptureVerses.filter {
                    it.bookName.equals(bookName, ignoreCase = true) &&
                        it.chapter == chapter &&
                        it.verse in verseRange
                }
            }

            if (matchedCached.isNotEmpty()) {
                val transName = matchedCached.first().translationName
                return PassageResult(
                    reference = reference,
                    verses = matchedCached,
                    combinedText = matchedCached.joinToString(" ") { "[${it.verse}] ${it.text}" },
                    translationName = transName,
                    translationNote = "Loaded from Offline Storage",
                    isFromOfflineCache = true
                )
            }
        }
        return null
    }

    private fun parseSimpleReference(reference: String): Triple<String, Int, IntRange>? {
        val match = Regex("^(.+?)\\s+(\\d+)(?::(\\d+)(?:-(\\d+))?)?$").find(reference.trim())
            ?: return null
        val bookRaw = match.groupValues[1].trim()
        val book = BibleCatalog.findBook(bookRaw)?.name
            ?: if (bookRaw.equals("Psalm", ignoreCase = true)) "Psalms" else bookRaw
        val chapter = match.groupValues[2].toIntOrNull() ?: return null
        val startVerse = match.groupValues[3].toIntOrNull() ?: 1
        val endVerse = match.groupValues[4].toIntOrNull() ?: if (match.groupValues[3].isBlank()) 200 else startVerse
        return Triple(book, chapter, startVerse..endVerse)
    }

    suspend fun searchVerses(
        query: String,
        translationId: String,
        allowNetwork: Boolean = true
    ): Result<List<BibleVerseItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = query.trim()
            if (trimmed.isBlank()) return@runCatching emptyList()

            val results = mutableListOf<BibleVerseItem>()

            if (allowNetwork && trimmed.any { it.isDigit() }) {
                runCatching {
                    val passage = apiService.getPassage(trimmed, translationId)
                    passage.verses.forEach { v ->
                        results.add(
                            BibleVerseItem(
                                bookName = v.bookName,
                                chapter = v.chapter,
                                verse = v.verse,
                                text = v.text.replace("\n", " ").trim(),
                                translationId = passage.translationId,
                                translationName = passage.translationName
                            )
                        )
                    }
                }
            }

            val cachedMatches = dao.searchCachedVerses(trimmed)
            val preferredMatches = cachedMatches.filter {
                it.translationId.equals(translationId, ignoreCase = true)
            }.ifEmpty { cachedMatches }

            preferredMatches.forEach { entity ->
                val item = BibleVerseItem(
                    bookName = entity.bookName,
                    chapter = entity.chapter,
                    verse = entity.verse,
                    text = entity.text,
                    translationId = entity.translationId,
                    translationName = entity.translationName
                )
                if (results.none {
                        it.bookName == item.bookName &&
                            it.chapter == item.chapter &&
                            it.verse == item.verse
                    }
                ) {
                    results.add(item)
                }
            }

            results
        }
    }

    suspend fun downloadBooksPack(
        books: List<BibleBook>,
        translationId: String,
        onProgress: (completed: Int, total: Int, currentLabel: String) -> Unit
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val totalChapters = books.sumOf { it.chapters }.coerceAtLeast(1)
            var completed = 0
            var newlyDownloaded = 0

            for (book in books) {
                for (ch in 1..book.chapters) {
                    currentCoroutineContext().ensureActive()
                    onProgress(completed, totalChapters, "${book.name} $ch")
                    val existing = dao.getChapterVerses(translationId, book.name, ch)
                    if (existing.isEmpty()) {
                        val response = apiService.getPassage("${book.name} $ch", translationId)
                        val entities = response.verses.map { v ->
                            CachedVerseEntity(
                                id = "${response.translationId}_${v.bookName}_${v.chapter}_${v.verse}",
                                translationId = response.translationId,
                                translationName = response.translationName,
                                bookName = v.bookName,
                                chapter = v.chapter,
                                verse = v.verse,
                                text = v.text.replace("\n", " ").trim()
                            )
                        }
                        if (entities.isNotEmpty()) {
                            dao.insertVerses(entities)
                            newlyDownloaded++
                        }
                    }
                    completed++
                }
            }
            onProgress(totalChapters, totalChapters, "Completed")
            newlyDownloaded
        }
    }

    suspend fun toggleBookmark(verse: BibleVerseItem): Boolean = withContext(Dispatchers.IO) {
        val id = "${verse.bookName}_${verse.chapter}_${verse.verse}_${verse.translationId}"
        val now = System.currentTimeMillis()
        val exists = dao.isBookmarked(id)
        if (exists) {
            dao.deleteBookmarkById(id)
            queueSyncItem("BOOKMARK_REMOVE", id, "${verse.bookName} ${verse.chapter}:${verse.verse}", now)
            false
        } else {
            dao.insertBookmark(
                BookmarkEntity(
                    id = id,
                    bookName = verse.bookName,
                    chapter = verse.chapter,
                    verse = verse.verse,
                    text = verse.text,
                    translationId = verse.translationId,
                    translationName = verse.translationName,
                    createdAt = now
                )
            )
            queueSyncItem("BOOKMARK_ADD", id, "${verse.bookName} ${verse.chapter}:${verse.verse}", now)
            true
        }
    }

    suspend fun removeBookmark(id: String) = withContext(Dispatchers.IO) {
        dao.deleteBookmarkById(id)
        queueSyncItem("BOOKMARK_REMOVE", id, id, System.currentTimeMillis())
    }

    suspend fun toggleHighlight(verse: BibleVerseItem, colorKey: String = "warm_amber"): Boolean =
        withContext(Dispatchers.IO) {
            val id = "${verse.bookName}_${verse.chapter}_${verse.verse}_${verse.translationId}"
            val now = System.currentTimeMillis()
            val exists = dao.isHighlighted(id)
            if (exists) {
                dao.deleteHighlightById(id)
                queueSyncItem("HIGHLIGHT_REMOVE", id, "${verse.bookName} ${verse.chapter}:${verse.verse}", now)
                false
            } else {
                dao.insertHighlight(
                    VerseHighlightEntity(
                        id = id,
                        bookName = verse.bookName,
                        chapter = verse.chapter,
                        verse = verse.verse,
                        text = verse.text,
                        translationId = verse.translationId,
                        colorKey = colorKey,
                        createdAt = now
                    )
                )
                queueSyncItem("HIGHLIGHT_ADD", id, "${verse.bookName} ${verse.chapter}:${verse.verse}", now)
                true
            }
        }

    suspend fun removeHighlight(id: String) = withContext(Dispatchers.IO) {
        dao.deleteHighlightById(id)
        queueSyncItem("HIGHLIGHT_REMOVE", id, id, System.currentTimeMillis())
    }

    suspend fun savePersonalNote(
        id: String? = null,
        bookName: String,
        chapter: Int,
        verse: Int?,
        title: String,
        content: String,
        translationId: String
    ) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val noteId = id ?: UUID.randomUUID().toString()
        val note = PersonalNoteEntity(
            id = noteId,
            bookName = bookName,
            chapter = chapter,
            verse = verse,
            title = title.trim(),
            content = content.trim(),
            translationId = translationId,
            updatedAt = now,
            isSynced = false
        )
        dao.upsertPersonalNote(note)
        queueSyncItem("NOTE", noteId, title.trim(), now)
    }

    suspend fun deletePersonalNote(id: String) = withContext(Dispatchers.IO) {
        dao.deletePersonalNoteById(id)
        queueSyncItem("NOTE_DELETE", id, id, System.currentTimeMillis())
    }

    suspend fun saveAiAnswer(
        question: String,
        answer: String,
        sourceLabel: String,
        referenceTag: String
    ) = withContext(Dispatchers.IO) {
        val entity = SavedAiAnswerEntity(
            id = UUID.randomUUID().toString(),
            question = question.trim(),
            answer = answer.trim(),
            sourceLabel = sourceLabel,
            referenceTag = referenceTag,
            createdAt = System.currentTimeMillis()
        )
        dao.insertSavedAiAnswer(entity)
    }

    suspend fun deleteSavedAiAnswer(id: String) = withContext(Dispatchers.IO) {
        dao.deleteSavedAiAnswerById(id)
    }

    suspend fun getCachedDailyContent(cacheKey: String): CachedDailyContentEntity? =
        withContext(Dispatchers.IO) { dao.getCachedDailyContent(cacheKey) }

    suspend fun getLatestCachedDailyContent(prefix: String): CachedDailyContentEntity? =
        withContext(Dispatchers.IO) { dao.getLatestCachedDailyContent(prefix) }

    suspend fun saveCachedDailyContent(entity: CachedDailyContentEntity) =
        withContext(Dispatchers.IO) { dao.upsertCachedDailyContent(entity) }

    private suspend fun queueSyncItem(
        entityType: String,
        entityId: String,
        summary: String,
        timestamp: Long
    ) {
        dao.upsertSyncQueueItem(
            SyncQueueItemEntity(
                id = "${entityType}_$entityId",
                entityType = entityType,
                entityId = entityId,
                payloadSummary = summary,
                updatedAt = timestamp,
                syncedAt = null
            )
        )
    }

    suspend fun getPendingSyncItems(): List<SyncQueueItemEntity> =
        withContext(Dispatchers.IO) { dao.getPendingSyncItems() }

    suspend fun markSyncCompleted(ids: List<String>, untilTimestamp: Long) = withContext(Dispatchers.IO) {
        if (ids.isNotEmpty()) {
            dao.markSyncItemsCompleted(ids, untilTimestamp)
        }
        dao.markNotesSyncedUntil(untilTimestamp)
    }

    suspend fun clearAllLocalBibleData() = withContext(Dispatchers.IO) {
        dao.clearBookmarks()
        dao.clearHighlights()
        dao.clearHistory()
        dao.clearCachedVerses()
        dao.clearDailyContent()
        dao.clearPersonalNotes()
        dao.clearSavedAiAnswers()
        dao.clearSyncQueue()
    }
}
