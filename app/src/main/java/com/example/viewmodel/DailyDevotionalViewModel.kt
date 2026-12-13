package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.DailyGospelReflection
import com.example.data.ai.HolyWordAiRepository
import com.example.data.bible.BibleCatalog
import com.example.data.bible.BibleRepository
import com.example.data.bible.BibleStudyData
import com.example.data.bible.DailyVerseSeed
import com.example.data.local.CachedDailyContentEntity
import com.example.data.network.ConnectivityMonitor
import com.example.data.offline.OfflineBibleKnowledge
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

private const val TAG = "DailyDevotionalVM"

data class DailyVerseData(
    val dateLabel: String,
    val reference: String,
    val bookName: String,
    val chapter: Int,
    val verseStart: Int = 1,
    val scriptureText: String,
    val translationName: String,
    val shortExplanation: String?,
    val isAiLoading: Boolean,
    val aiError: String?,
    val isOfflineFallback: Boolean = false,
    val explanationSource: String = "AI Insight"
)

sealed interface DailyVerseUiState {
    data object Loading : DailyVerseUiState
    data class Success(val data: DailyVerseData) : DailyVerseUiState
    data class Error(val message: String) : DailyVerseUiState
}

data class DailyGospelData(
    val dateLabel: String,
    val gospelAuthor: String,
    val reference: String,
    val title: String,
    val chapter: Int,
    val scriptureText: String,
    val translationName: String,
    val reflection: DailyGospelReflection?,
    val isAiLoading: Boolean,
    val aiError: String?,
    val isOfflineFallback: Boolean = false,
    val reflectionSource: String = "Cloud AI Reflection"
)

sealed interface DailyGospelUiState {
    data object Loading : DailyGospelUiState
    data class Success(val data: DailyGospelData) : DailyGospelUiState
    data class Error(val message: String) : DailyGospelUiState
}

data class AdminDailyVerseOverride(
    val reference: String,
    val bookName: String,
    val chapter: Int,
    val verseStart: Int,
    val scriptureText: String
)

class DailyDevotionalViewModel(
    private val bibleRepository: BibleRepository,
    private val aiRepository: HolyWordAiRepository,
    private val connectivityMonitor: ConnectivityMonitor
) : ViewModel() {

    private val _verseState = MutableStateFlow<DailyVerseUiState>(DailyVerseUiState.Loading)
    val verseState: StateFlow<DailyVerseUiState> = _verseState.asStateFlow()

    private val _gospelState = MutableStateFlow<DailyGospelUiState>(DailyGospelUiState.Loading)
    val gospelState: StateFlow<DailyGospelUiState> = _gospelState.asStateFlow()

    private var currentVerseOffset = 0
    private var currentGospelOffset = 0
    private var lastTranslationId: String = ""
    private var lastLanguage: String = ""
    private var adminOverride: AdminDailyVerseOverride? = null

    init {
        viewModelScope.launch {
            connectivityMonitor.snapshot
                .map { it.canUseCloudAi }
                .distinctUntilChanged()
                .collect { canUseCloud ->
                    if (canUseCloud && lastTranslationId.isNotBlank()) {
                        val v = (_verseState.value as? DailyVerseUiState.Success)?.data
                        if (v != null && v.isOfflineFallback) {
                            loadDailyVerse(lastTranslationId, lastLanguage)
                        }
                        val g = (_gospelState.value as? DailyGospelUiState.Success)?.data
                        if (g != null && g.isOfflineFallback) {
                            loadDailyGospel(lastTranslationId, lastLanguage, currentGospelOffset)
                        }
                    }
                }
        }
    }

    fun syncAdminVerseOverride(
        override: AdminDailyVerseOverride?,
        translationId: String,
        language: String
    ) {
        if (adminOverride == override) return
        adminOverride = override
        if (translationId.isNotBlank()) {
            loadDailyVerse(translationId, language, forceRefreshAi = false)
        }
    }

    fun ensureLoaded(translationId: String, language: String) {
        if (translationId == lastTranslationId && language == lastLanguage &&
            _verseState.value is DailyVerseUiState.Success &&
            _gospelState.value is DailyGospelUiState.Success
        ) {
            return
        }
        lastTranslationId = translationId
        lastLanguage = language
        loadDailyVerse(translationId, language)
        loadDailyGospel(translationId, language, currentGospelOffset)
    }

    fun shuffleDailyVerse(translationId: String, language: String) {
        currentVerseOffset = (currentVerseOffset + 1) % BibleStudyData.randomDailyVerses.size
        loadDailyVerse(translationId, language, forceRefreshAi = false, ignoreAdminOverride = true)
    }

    private fun currentVerseSeed(): DailyVerseSeed {
        val list = BibleStudyData.randomDailyVerses
        return list[((currentVerseOffset % list.size) + list.size) % list.size]
    }

    fun loadDailyVerse(
        translationId: String,
        language: String,
        forceRefreshAi: Boolean = false,
        ignoreAdminOverride: Boolean = false
    ) {
        lastTranslationId = translationId
        lastLanguage = language
        viewModelScope.launch {
            val today = LocalDate.now()
            val activeOverride = if (!ignoreAdminOverride) adminOverride else null
            if (activeOverride != null && activeOverride.reference.isNotBlank() && activeOverride.scriptureText.isNotBlank()) {
                val transName = BibleCatalog.translationById(translationId).fullName
                _verseState.value = DailyVerseUiState.Success(
                    DailyVerseData(
                        dateLabel = today.toString(),
                        reference = activeOverride.reference,
                        bookName = activeOverride.bookName.ifBlank { "Psalms" },
                        chapter = activeOverride.chapter.coerceAtLeast(1),
                        verseStart = activeOverride.verseStart.coerceAtLeast(1),
                        scriptureText = activeOverride.scriptureText,
                        translationName = transName,
                        shortExplanation = OfflineBibleKnowledge.getOfflineReflectionForVerse(activeOverride.reference),
                        isAiLoading = false,
                        aiError = null,
                        isOfflineFallback = false,
                        explanationSource = "Admin Daily Verse"
                    )
                )
                return@launch
            }

            val seed = currentVerseSeed()
            val cacheKey = "verse_${today}_${seed.reference}_${translationId}_${language}"
            val canUseCloud = connectivityMonitor.snapshot.value.canUseCloudAi

            // Immediately display starter verse if available so initial frame never flashes blank
            val localStarter = OfflineBibleKnowledge.starterScriptureVerses.firstOrNull {
                it.bookName.equals(seed.bookName, ignoreCase = true) &&
                    it.chapter == seed.chapter &&
                    it.verse == seed.verseStart &&
                    it.translationId.equals(translationId, ignoreCase = true)
            } ?: OfflineBibleKnowledge.starterScriptureVerses.firstOrNull {
                it.bookName.equals(seed.bookName, ignoreCase = true) &&
                    it.chapter == seed.chapter &&
                    it.verse == seed.verseStart
            }

            if (localStarter != null && _verseState.value !is DailyVerseUiState.Success) {
                _verseState.value = DailyVerseUiState.Success(
                    DailyVerseData(
                        dateLabel = today.toString(),
                        reference = seed.reference,
                        bookName = seed.bookName,
                        chapter = seed.chapter,
                        verseStart = seed.verseStart,
                        scriptureText = localStarter.text,
                        translationName = BibleCatalog.translationById(translationId).fullName,
                        shortExplanation = OfflineBibleKnowledge.getOfflineReflectionForVerse(seed.reference),
                        isAiLoading = false,
                        aiError = null,
                        isOfflineFallback = !canUseCloud,
                        explanationSource = if (canUseCloud) "Editorial Study Note" else "Offline Study Note"
                    )
                )
            } else if (_verseState.value !is DailyVerseUiState.Success) {
                _verseState.value = DailyVerseUiState.Loading
            }

            try {
                val cached = if (!forceRefreshAi) bibleRepository.getCachedDailyContent(cacheKey) else null
                if (cached != null && cached.shortExplanation.isNotBlank()) {
                    _verseState.value = DailyVerseUiState.Success(
                        DailyVerseData(
                            dateLabel = today.toString(),
                            reference = cached.reference,
                            bookName = seed.bookName,
                            chapter = seed.chapter,
                            verseStart = seed.verseStart,
                            scriptureText = cached.scriptureText,
                            translationName = cached.translationName,
                            shortExplanation = cached.shortExplanation,
                            isAiLoading = false,
                            aiError = null,
                            isOfflineFallback = false,
                            explanationSource = if (canUseCloud) "Saved AI Insight" else "Saved Offline Insight"
                        )
                    )
                    return@launch
                }

                val passageResult = bibleRepository.getPassage(
                    reference = seed.reference,
                    translationId = translationId,
                    allowNetwork = canUseCloud
                )

                val passage = passageResult.getOrNull()
                if (passage == null) {
                    if (localStarter != null) {
                        _verseState.value = DailyVerseUiState.Success(
                            DailyVerseData(
                                dateLabel = today.toString(),
                                reference = seed.reference,
                                bookName = seed.bookName,
                                chapter = seed.chapter,
                                verseStart = seed.verseStart,
                                scriptureText = localStarter.text,
                                translationName = localStarter.translationName,
                                shortExplanation = OfflineBibleKnowledge.getOfflineReflectionForVerse(seed.reference),
                                isAiLoading = false,
                                aiError = null,
                                isOfflineFallback = true,
                                explanationSource = "Preloaded Offline Study Note"
                            )
                        )
                    } else {
                        val fallback = BibleStudyData.kjvStarterVerses.first()
                        _verseState.value = DailyVerseUiState.Success(
                            DailyVerseData(
                                dateLabel = today.toString(),
                                reference = "${fallback.bookName} ${fallback.chapter}:${fallback.verse}",
                                bookName = fallback.bookName,
                                chapter = fallback.chapter,
                                verseStart = fallback.verse,
                                scriptureText = fallback.text,
                                translationName = fallback.translationName,
                                shortExplanation = OfflineBibleKnowledge.getOfflineReflectionForVerse("${fallback.bookName} ${fallback.chapter}:${fallback.verse}"),
                                isAiLoading = false,
                                aiError = null,
                                isOfflineFallback = true,
                                explanationSource = "Preloaded Offline Study Note"
                            )
                        )
                    }
                    return@launch
                }

                val cleanScripture = passage.verses.joinToString(" ") { it.text }.ifBlank {
                    passage.combinedText
                }

                if (!canUseCloud) {
                    _verseState.value = DailyVerseUiState.Success(
                        DailyVerseData(
                            dateLabel = today.toString(),
                            reference = passage.reference,
                            bookName = seed.bookName,
                            chapter = seed.chapter,
                            verseStart = seed.verseStart,
                            scriptureText = cleanScripture,
                            translationName = passage.translationName,
                            shortExplanation = OfflineBibleKnowledge.getOfflineReflectionForVerse(passage.reference),
                            isAiLoading = false,
                            aiError = null,
                            isOfflineFallback = true,
                            explanationSource = "Preloaded Offline Study Note"
                        )
                    )
                    return@launch
                }

                val baseData = DailyVerseData(
                    dateLabel = today.toString(),
                    reference = passage.reference,
                    bookName = seed.bookName,
                    chapter = seed.chapter,
                    verseStart = seed.verseStart,
                    scriptureText = cleanScripture,
                    translationName = passage.translationName,
                    shortExplanation = null,
                    isAiLoading = true,
                    aiError = null,
                    isOfflineFallback = false,
                    explanationSource = "Cloud AI Insight"
                )
                _verseState.value = DailyVerseUiState.Success(baseData)

                val insight = aiRepository.explainDailyVerse(
                    reference = passage.reference,
                    verifiedScriptureText = cleanScripture,
                    language = language
                )

                bibleRepository.saveCachedDailyContent(
                    CachedDailyContentEntity(
                        cacheKey = cacheKey,
                        reference = passage.reference,
                        title = "",
                        gospelAuthor = "",
                        scriptureText = cleanScripture,
                        translationName = passage.translationName,
                        shortExplanation = insight.shortExplanation,
                        gospelSummary = "",
                        messageExplanation = "",
                        mainLesson = "",
                        spiritualReflection = "",
                        practicalApplication = "",
                        closingPrayer = ""
                    )
                )

                _verseState.value = DailyVerseUiState.Success(
                    baseData.copy(
                        shortExplanation = insight.shortExplanation,
                        isAiLoading = false,
                        aiError = null,
                        isOfflineFallback = false,
                        explanationSource = "Cloud AI Insight"
                    )
                )
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Daily verse AI timed out; using offline fallback", e)
                applyVerseOfflineReflectionFallback()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Daily verse AI unavailable; using offline fallback", e)
                applyVerseOfflineReflectionFallback()
            }
        }
    }

    private fun applyVerseOfflineReflectionFallback() {
        val current = (_verseState.value as? DailyVerseUiState.Success)?.data
        if (current != null) {
            _verseState.value = DailyVerseUiState.Success(
                current.copy(
                    shortExplanation = OfflineBibleKnowledge.getOfflineReflectionForVerse(current.reference),
                    isAiLoading = false,
                    aiError = null,
                    isOfflineFallback = true,
                    explanationSource = "Preloaded Offline Study Note"
                )
            )
        } else {
            val starter = BibleStudyData.kjvStarterVerses.first()
            val ref = "${starter.bookName} ${starter.chapter}:${starter.verse}"
            _verseState.value = DailyVerseUiState.Success(
                DailyVerseData(
                    dateLabel = LocalDate.now().toString(),
                    reference = ref,
                    bookName = starter.bookName,
                    chapter = starter.chapter,
                    verseStart = starter.verse,
                    scriptureText = starter.text,
                    translationName = starter.translationName,
                    shortExplanation = OfflineBibleKnowledge.getOfflineReflectionForVerse(ref),
                    isAiLoading = false,
                    aiError = null,
                    isOfflineFallback = true,
                    explanationSource = "Preloaded Offline Study Note"
                )
            )
        }
    }

    fun loadDailyGospel(
        translationId: String,
        language: String,
        offset: Int = currentGospelOffset,
        forceRefreshAi: Boolean = false
    ) {
        currentGospelOffset = offset
        lastTranslationId = translationId
        lastLanguage = language
        viewModelScope.launch {
            _gospelState.value = DailyGospelUiState.Loading
            val today = LocalDate.now()
            val seed = BibleCatalog.getDailyGospelSeed(today, offset)
            val cacheKey = "gospel_${today}_${offset}_${translationId}_${language}"
            val canUseCloud = connectivityMonitor.snapshot.value.canUseCloudAi

            try {
                val cached = if (!forceRefreshAi) bibleRepository.getCachedDailyContent(cacheKey) else null
                if (cached != null && cached.gospelSummary.isNotBlank()) {
                    _gospelState.value = DailyGospelUiState.Success(
                        DailyGospelData(
                            dateLabel = today.toString(),
                            gospelAuthor = cached.gospelAuthor,
                            reference = cached.reference,
                            title = cached.title,
                            chapter = seed.chapter,
                            scriptureText = cached.scriptureText,
                            translationName = cached.translationName,
                            reflection = DailyGospelReflection(
                                gospelSummary = cached.gospelSummary,
                                messageExplanation = cached.messageExplanation,
                                mainLesson = cached.mainLesson,
                                spiritualReflection = cached.spiritualReflection,
                                practicalApplication = cached.practicalApplication,
                                closingPrayer = cached.closingPrayer
                            ),
                            isAiLoading = false,
                            aiError = null,
                            isOfflineFallback = false,
                            reflectionSource = if (canUseCloud) "Saved AI Reflection" else "Saved Offline Reflection"
                        )
                    )
                    return@launch
                }

                val passage = bibleRepository.getPassage(
                    reference = seed.reference,
                    translationId = translationId,
                    allowNetwork = canUseCloud
                ).getOrNull()

                if (passage == null) {
                    val latestSaved = bibleRepository.getLatestCachedDailyContent("gospel_")
                    if (latestSaved != null) {
                        _gospelState.value = DailyGospelUiState.Success(
                            DailyGospelData(
                                dateLabel = "Saved Offline",
                                gospelAuthor = latestSaved.gospelAuthor.ifBlank { seed.gospelAuthor },
                                reference = latestSaved.reference,
                                title = latestSaved.title.ifBlank { seed.title },
                                chapter = seed.chapter,
                                scriptureText = latestSaved.scriptureText,
                                translationName = latestSaved.translationName,
                                reflection = if (latestSaved.gospelSummary.isNotBlank()) {
                                    DailyGospelReflection(
                                        gospelSummary = latestSaved.gospelSummary,
                                        messageExplanation = latestSaved.messageExplanation,
                                        mainLesson = latestSaved.mainLesson,
                                        spiritualReflection = latestSaved.spiritualReflection,
                                        practicalApplication = latestSaved.practicalApplication,
                                        closingPrayer = latestSaved.closingPrayer
                                    )
                                } else {
                                    OfflineBibleKnowledge.getOfflineGospelReflection(seed.gospelAuthor, latestSaved.reference)
                                },
                                isAiLoading = false,
                                aiError = null,
                                isOfflineFallback = true,
                                reflectionSource = "Saved Offline Gospel"
                            )
                        )
                    } else {
                        val offlineBeatitudes = OfflineBibleKnowledge.starterScriptureVerses
                            .filter { it.bookName == "Matthew" && it.chapter == 5 }
                            .joinToString("\n") { "${it.verse}  ${it.text}" }
                        _gospelState.value = DailyGospelUiState.Success(
                            DailyGospelData(
                                dateLabel = today.toString(),
                                gospelAuthor = "Matthew",
                                reference = "Matthew 5:3-9",
                                title = "The Beatitudes",
                                chapter = 5,
                                scriptureText = offlineBeatitudes,
                                translationName = "World English Bible",
                                reflection = OfflineBibleKnowledge.getOfflineGospelReflection("Matthew", "Matthew 5:3-9"),
                                isAiLoading = false,
                                aiError = null,
                                isOfflineFallback = true,
                                reflectionSource = "Preloaded Offline Gospel Study"
                            )
                        )
                    }
                    return@launch
                }

                val formattedScripture = passage.verses.joinToString("\n") {
                    "${it.verse}  ${it.text}"
                }.ifBlank { passage.combinedText }

                if (!canUseCloud) {
                    _gospelState.value = DailyGospelUiState.Success(
                        DailyGospelData(
                            dateLabel = today.toString(),
                            gospelAuthor = seed.gospelAuthor,
                            reference = passage.reference,
                            title = seed.title,
                            chapter = seed.chapter,
                            scriptureText = formattedScripture,
                            translationName = passage.translationName,
                            reflection = OfflineBibleKnowledge.getOfflineGospelReflection(seed.gospelAuthor, passage.reference),
                            isAiLoading = false,
                            aiError = null,
                            isOfflineFallback = true,
                            reflectionSource = "Preloaded Offline Gospel Study"
                        )
                    )
                    return@launch
                }

                val baseData = DailyGospelData(
                    dateLabel = today.toString(),
                    gospelAuthor = seed.gospelAuthor,
                    reference = passage.reference,
                    title = seed.title,
                    chapter = seed.chapter,
                    scriptureText = formattedScripture,
                    translationName = passage.translationName,
                    reflection = null,
                    isAiLoading = true,
                    aiError = null,
                    isOfflineFallback = false,
                    reflectionSource = "Cloud AI Reflection"
                )
                _gospelState.value = DailyGospelUiState.Success(baseData)

                val reflection = aiRepository.generateGospelReflection(
                    gospelAuthor = seed.gospelAuthor,
                    reference = passage.reference,
                    verifiedScriptureText = formattedScripture,
                    language = language
                )

                bibleRepository.saveCachedDailyContent(
                    CachedDailyContentEntity(
                        cacheKey = cacheKey,
                        reference = passage.reference,
                        title = seed.title,
                        gospelAuthor = seed.gospelAuthor,
                        scriptureText = formattedScripture,
                        translationName = passage.translationName,
                        shortExplanation = "",
                        gospelSummary = reflection.gospelSummary,
                        messageExplanation = reflection.messageExplanation,
                        mainLesson = reflection.mainLesson,
                        spiritualReflection = reflection.spiritualReflection,
                        practicalApplication = reflection.practicalApplication,
                        closingPrayer = reflection.closingPrayer
                    )
                )

                _gospelState.value = DailyGospelUiState.Success(
                    baseData.copy(
                        reflection = reflection,
                        isAiLoading = false,
                        aiError = null,
                        isOfflineFallback = false,
                        reflectionSource = "Cloud AI Reflection"
                    )
                )
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Daily Gospel AI timed out; using offline fallback", e)
                applyGospelOfflineFallback(seed.gospelAuthor)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Daily Gospel AI unavailable; using offline fallback", e)
                applyGospelOfflineFallback(seed.gospelAuthor)
            }
        }
    }

    private fun applyGospelOfflineFallback(author: String) {
        val current = (_gospelState.value as? DailyGospelUiState.Success)?.data
        if (current != null) {
            _gospelState.value = DailyGospelUiState.Success(
                current.copy(
                    reflection = OfflineBibleKnowledge.getOfflineGospelReflection(author, current.reference),
                    isAiLoading = false,
                    aiError = null,
                    isOfflineFallback = true,
                    reflectionSource = "Preloaded Offline Gospel Study"
                )
            )
        } else {
            val offlineBeatitudes = OfflineBibleKnowledge.starterScriptureVerses
                .filter { it.bookName == "Matthew" && it.chapter == 5 }
                .joinToString("\n") { "${it.verse}  ${it.text}" }
            _gospelState.value = DailyGospelUiState.Success(
                DailyGospelData(
                    dateLabel = LocalDate.now().toString(),
                    gospelAuthor = "Matthew",
                    reference = "Matthew 5:3-9",
                    title = "The Beatitudes",
                    chapter = 5,
                    scriptureText = offlineBeatitudes,
                    translationName = "World English Bible",
                    reflection = OfflineBibleKnowledge.getOfflineGospelReflection("Matthew", "Matthew 5:3-9"),
                    isAiLoading = false,
                    aiError = null,
                    isOfflineFallback = true,
                    reflectionSource = "Preloaded Offline Gospel Study"
                )
            )
        }
    }

    fun selectNextGospelReading(translationId: String, language: String) {
        loadDailyGospel(translationId, language, currentGospelOffset + 1)
    }

    fun resetToTodaysGospel(translationId: String, language: String) {
        loadDailyGospel(translationId, language, 0)
    }

    class Factory(
        private val bibleRepository: BibleRepository,
        private val aiRepository: HolyWordAiRepository,
        private val connectivityMonitor: ConnectivityMonitor
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DailyDevotionalViewModel(bibleRepository, aiRepository, connectivityMonitor) as T
        }
    }
}
