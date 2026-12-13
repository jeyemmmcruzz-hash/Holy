package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.HolyWordAiRepository
import com.example.data.bible.BibleBook
import com.example.data.bible.BibleCatalog
import com.example.data.bible.BibleRepository
import com.example.data.bible.BibleStudyData
import com.example.data.bible.BibleVerseItem
import com.example.data.bible.StudyTopicGroup
import com.example.data.bible.Testament
import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedDailyContentEntity
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.VerseHighlightEntity
import com.example.data.network.ConnectivityMonitor
import com.example.data.offline.OfflineBibleKnowledge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ChapterUiState {
    data object Idle : ChapterUiState
    data object Loading : ChapterUiState
    data class Success(
        val book: BibleBook,
        val chapter: Int,
        val verses: List<BibleVerseItem>,
        val translationName: String
    ) : ChapterUiState
    data class Error(val book: BibleBook, val chapter: Int, val message: String) : ChapterUiState
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Searching : SearchUiState
    data class Results(
        val matchingBooks: List<BibleBook>,
        val verses: List<BibleVerseItem>,
        val topicGroup: StudyTopicGroup? = null,
        val relatedTopics: List<StudyTopicGroup> = emptyList()
    ) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

fun chapterCacheKey(translationId: String, bookName: String, chapter: Int): String {
    return "${translationId}_${bookName}_$chapter"
}

class BibleLibraryViewModel(
    private val bibleRepository: BibleRepository,
    private val connectivityMonitor: ConnectivityMonitor,
    private val aiRepository: HolyWordAiRepository = HolyWordAiRepository()
) : ViewModel() {

    private val defaultBook = BibleCatalog.findBook("2 Chronicles") ?: BibleCatalog.allBooks.first()

    private val _selectedTestament = MutableStateFlow(defaultBook.testament)
    val selectedTestament: StateFlow<Testament> = _selectedTestament.asStateFlow()

    private val _selectedBook = MutableStateFlow(defaultBook)
    val selectedBook: StateFlow<BibleBook> = _selectedBook.asStateFlow()

    private val _selectedChapter = MutableStateFlow(24)
    val selectedChapter: StateFlow<Int> = _selectedChapter.asStateFlow()

    private val _highlightedVerse = MutableStateFlow<Int?>(null)
    val highlightedVerse: StateFlow<Int?> = _highlightedVerse.asStateFlow()

    private val _chapterState = MutableStateFlow<ChapterUiState>(ChapterUiState.Idle)
    val chapterState: StateFlow<ChapterUiState> = _chapterState.asStateFlow()

    private val _cachedChapters = MutableStateFlow<Map<String, List<BibleVerseItem>>>(emptyMap())
    val cachedChapters: StateFlow<Map<String, List<BibleVerseItem>>> = _cachedChapters.asStateFlow()

    private val _chapterErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val chapterErrors: StateFlow<Map<String, String>> = _chapterErrors.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _verseAiCommentary = MutableStateFlow<Map<String, String>>(emptyMap())
    val verseAiCommentary: StateFlow<Map<String, String>> = _verseAiCommentary.asStateFlow()

    private val _loadingAiCommentaryKeys = MutableStateFlow<Set<String>>(emptySet())
    val loadingAiCommentaryKeys: StateFlow<Set<String>> = _loadingAiCommentaryKeys.asStateFlow()

    val bookmarks: StateFlow<List<BookmarkEntity>> = bibleRepository.bookmarksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val highlights: StateFlow<List<VerseHighlightEntity>> = bibleRepository.highlightsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<ReadingHistoryEntity>> = bibleRepository.historyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<PersonalNoteEntity>> = bibleRepository.notesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedDailyContent: StateFlow<List<CachedDailyContentEntity>> = bibleRepository.savedDailyContentFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTestament(testament: Testament) {
        _selectedTestament.value = testament
    }

    fun openBookChapter(
        bookName: String,
        chapter: Int,
        translationId: String,
        highlightVerse: Int? = null
    ) {
        val book = BibleCatalog.findBook(bookName) ?: BibleCatalog.allBooks.first()
        val safeChapter = chapter.coerceIn(1, book.chapters)
        _selectedTestament.value = book.testament
        _selectedBook.value = book
        _selectedChapter.value = safeChapter
        _highlightedVerse.value = highlightVerse
        loadChapter(book, safeChapter, translationId)
        if (!connectivityMonitor.snapshot.value.shouldMinimizeData) {
            prefetchAdjacent(book, safeChapter, translationId)
        }
    }

    fun openRandomChapter(translationId: String): Pair<String, Int> {
        val randomBook = BibleCatalog.allBooks.random()
        val randomChapter = (1..randomBook.chapters).random()
        openBookChapter(randomBook.name, randomChapter, translationId, null)
        return randomBook.name to randomChapter
    }

    fun ensureChapterLoaded(book: BibleBook, chapter: Int, translationId: String) {
        val safeChapter = chapter.coerceIn(1, book.chapters)
        val key = chapterCacheKey(translationId, book.name, safeChapter)
        if (_cachedChapters.value.containsKey(key)) return
        viewModelScope.launch {
            fetchAndCacheChapter(book, safeChapter, translationId, recordHistory = false)
        }
    }

    private fun prefetchAdjacent(book: BibleBook, chapter: Int, translationId: String) {
        if (!connectivityMonitor.snapshot.value.hasInternet) return
        if (chapter > 1) {
            ensureChapterLoaded(book, chapter - 1, translationId)
        }
        if (chapter < book.chapters) {
            ensureChapterLoaded(book, chapter + 1, translationId)
        }
    }

    fun loadChapter(book: BibleBook, chapter: Int, translationId: String) {
        val key = chapterCacheKey(translationId, book.name, chapter)
        val allowNetwork = connectivityMonitor.snapshot.value.hasInternet
        viewModelScope.launch {
            val existing = _cachedChapters.value[key]
            if (existing == null) {
                _chapterState.value = ChapterUiState.Loading
            } else {
                val transName = existing.firstOrNull()?.translationName
                    ?: BibleCatalog.translationById(translationId).fullName
                _chapterState.value = ChapterUiState.Success(
                    book = book,
                    chapter = chapter,
                    verses = existing,
                    translationName = transName
                )
            }

            _chapterErrors.update { it - key }
            val result = bibleRepository.getChapter(
                bookName = book.name,
                chapter = chapter,
                translationId = translationId,
                recordHistory = true,
                allowNetwork = allowNetwork
            )
            result.onSuccess { verses ->
                _cachedChapters.update { it + (key to verses) }
                val transName = verses.firstOrNull()?.translationName
                    ?: BibleCatalog.translationById(translationId).fullName
                if (_selectedBook.value.name == book.name && _selectedChapter.value == chapter) {
                    _chapterState.value = ChapterUiState.Success(
                        book = book,
                        chapter = chapter,
                        verses = verses,
                        translationName = transName
                    )
                }
            }.onFailure { err ->
                val message = err.localizedMessage ?: "Failed to load ${book.name} $chapter."
                _chapterErrors.update { it + (key to message) }
                if (_selectedBook.value.name == book.name && _selectedChapter.value == chapter) {
                    _chapterState.value = ChapterUiState.Error(
                        book = book,
                        chapter = chapter,
                        message = message
                    )
                }
            }
        }
    }

    private suspend fun fetchAndCacheChapter(
        book: BibleBook,
        chapter: Int,
        translationId: String,
        recordHistory: Boolean
    ) {
        val key = chapterCacheKey(translationId, book.name, chapter)
        _chapterErrors.update { it - key }
        val allowNetwork = connectivityMonitor.snapshot.value.hasInternet
        val result = bibleRepository.getChapter(
            bookName = book.name,
            chapter = chapter,
            translationId = translationId,
            recordHistory = recordHistory,
            allowNetwork = allowNetwork
        )
        result.onSuccess { verses ->
            _cachedChapters.update { it + (key to verses) }
        }.onFailure { err ->
            val message = err.localizedMessage ?: "Failed to load ${book.name} $chapter."
            _chapterErrors.update { it + (key to message) }
        }
    }

    fun requestVerseAiCommentary(verse: BibleVerseItem, language: String) {
        val key = "${verse.bookName}_${verse.chapter}_${verse.verse}_${verse.translationId}"
        if (_verseAiCommentary.value.containsKey(key) || _loadingAiCommentaryKeys.value.contains(key)) {
            return
        }
        val canUseCloud = connectivityMonitor.snapshot.value.canUseCloudAi
        if (!canUseCloud) {
            val fallback = OfflineBibleKnowledge.getOfflineReflectionForVerse(
                "${verse.bookName} ${verse.chapter}:${verse.verse}"
            )
            _verseAiCommentary.update { it + (key to fallback) }
            return
        }
        viewModelScope.launch {
            _loadingAiCommentaryKeys.update { it + key }
            try {
                val insight = aiRepository.explainDailyVerse(
                    reference = "${verse.bookName} ${verse.chapter}:${verse.verse}",
                    verifiedScriptureText = verse.text,
                    language = language
                )
                _verseAiCommentary.update { it + (key to insight.shortExplanation) }
            } catch (_: Exception) {
                val fallback = OfflineBibleKnowledge.getOfflineReflectionForVerse(
                    "${verse.bookName} ${verse.chapter}:${verse.verse}"
                )
                _verseAiCommentary.update { it + (key to fallback) }
            } finally {
                _loadingAiCommentaryKeys.update { it - key }
            }
        }
    }

    fun toggleBookmark(verse: BibleVerseItem) {
        viewModelScope.launch {
            bibleRepository.toggleBookmark(verse)
        }
    }

    fun removeBookmark(id: String) {
        viewModelScope.launch {
            bibleRepository.removeBookmark(id)
        }
    }

    fun toggleHighlight(verse: BibleVerseItem) {
        viewModelScope.launch {
            bibleRepository.toggleHighlight(verse)
        }
    }

    fun removeHighlight(id: String) {
        viewModelScope.launch {
            bibleRepository.removeHighlight(id)
        }
    }

    fun savePersonalNote(
        id: String? = null,
        bookName: String,
        chapter: Int,
        verse: Int?,
        title: String,
        content: String,
        translationId: String
    ) {
        if (title.isBlank() && content.isBlank()) return
        viewModelScope.launch {
            bibleRepository.savePersonalNote(
                id = id,
                bookName = bookName,
                chapter = chapter,
                verse = verse,
                title = title.ifBlank { "$bookName $chapter${verse?.let { ":$it" } ?: ""}" },
                content = content,
                translationId = translationId
            )
        }
    }

    fun deletePersonalNote(id: String) {
        viewModelScope.launch {
            bibleRepository.deletePersonalNote(id)
        }
    }

    fun updateSearchQuery(query: String, translationId: String) {
        _searchQuery.value = query
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            _searchState.value = SearchUiState.Idle
            return
        }
        val matchingBooks = BibleCatalog.allBooks.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                it.category.contains(trimmed, ignoreCase = true)
        }
        val matchingTopics = BibleStudyData.findMatchingTopics(trimmed)
        val topicGroup = matchingTopics.firstOrNull()

        if (trimmed.length < 2) {
            _searchState.value = SearchUiState.Results(
                matchingBooks = matchingBooks,
                verses = emptyList(),
                topicGroup = topicGroup,
                relatedTopics = matchingTopics
            )
            return
        }
        val allowNetwork = connectivityMonitor.snapshot.value.hasInternet
        viewModelScope.launch {
            _searchState.value = SearchUiState.Searching
            val result = bibleRepository.searchVerses(trimmed, translationId, allowNetwork = allowNetwork)
            result.onSuccess { verses ->
                _searchState.value = SearchUiState.Results(
                    matchingBooks = matchingBooks,
                    verses = verses,
                    topicGroup = topicGroup,
                    relatedTopics = matchingTopics
                )
            }.onFailure { err ->
                _searchState.value = SearchUiState.Error(
                    err.localizedMessage ?: "Search failed."
                )
            }
        }
    }

    class Factory(
        private val bibleRepository: BibleRepository,
        private val connectivityMonitor: ConnectivityMonitor,
        private val aiRepository: HolyWordAiRepository = HolyWordAiRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BibleLibraryViewModel(bibleRepository, connectivityMonitor, aiRepository) as T
        }
    }
}
