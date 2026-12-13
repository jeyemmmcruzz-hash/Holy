package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.bible.BibleBook
import com.example.data.bible.BibleCatalog
import com.example.data.bible.BibleStudyData
import com.example.data.bible.BibleVerseItem
import com.example.data.bible.Testament
import com.example.data.local.BookmarkEntity
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.ReadingHistoryEntity
import com.example.data.local.VerseHighlightEntity
import com.example.data.preferences.UserPreferences
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassShimmerLine
import com.example.ui.components.LiquidGlassTextField
import com.example.ui.components.PaperCard
import com.example.ui.theme.AppSansFontFamily
import com.example.ui.theme.LocalPaperPalette
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.ScriptureFontFamily
import com.example.viewmodel.ChapterUiState
import com.example.viewmodel.SearchUiState
import com.example.viewmodel.chapterCacheKey
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

enum class BibleSubView(val depth: Int) {
    BOOKS(0),
    BOOKMARKS(1),
    HISTORY(1),
    NOTES(1),
    CHAPTER_PICKER(1),
    READER(2)
}

private enum class StudyPanelTab {
    COMMENTARY,
    CROSS_REFS
}

private enum class CommentarySource(val shortLabel: String) {
    TOSN("TOSN"),
    AI_STUDY("AI Study"),
    MY_NOTES("My Notes")
}

@Composable
fun BibleLibraryScreen(
    subView: BibleSubView,
    onSubViewChange: (BibleSubView) -> Unit,
    selectedTestament: Testament,
    onSelectTestament: (Testament) -> Unit,
    selectedBook: BibleBook,
    selectedChapter: Int,
    highlightedVerse: Int?,
    chapterState: ChapterUiState,
    cachedChapters: Map<String, List<BibleVerseItem>>,
    chapterErrors: Map<String, String>,
    searchQuery: String,
    searchState: SearchUiState,
    bookmarks: List<BookmarkEntity>,
    highlights: List<VerseHighlightEntity>,
    history: List<ReadingHistoryEntity>,
    notes: List<PersonalNoteEntity>,
    verseAiCommentary: Map<String, String>,
    loadingAiCommentaryKeys: Set<String>,
    preferences: UserPreferences,
    autoPlayAudioTrigger: Int = 0,
    onSearchQueryChange: (String) -> Unit,
    onOpenBookChapter: (String, Int, Int?) -> Unit,
    onEnsureChapterLoaded: (BibleBook, Int) -> Unit,
    onToggleBookmark: (BibleVerseItem) -> Unit,
    onToggleHighlight: (BibleVerseItem) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onSaveNote: (id: String?, bookName: String, chapter: Int, verse: Int?, title: String, content: String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onDownloadBook: (BibleBook) -> Unit,
    onOpenOfflineHub: () -> Unit,
    onSelectTranslation: (String) -> Unit,
    onAdjustFontSize: (Float) -> Unit,
    onRequestAiCommentary: (BibleVerseItem) -> Unit,
    onAskAiAboutVerse: (BibleVerseItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val paper = LocalPaperPalette.current
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()
    val scrollPositions = remember { mutableStateMapOf<String, Pair<Int, Int>>() }

    var showBookPickerDialog by remember { mutableStateOf(false) }
    var showTranslationMenu by remember { mutableStateOf(false) }
    var showFontSliderDialog by remember { mutableStateOf(false) }

    // Floating Commentary & Cross-Refs Modal State
    var activeStudyVerse by remember { mutableStateOf<BibleVerseItem?>(null) }
    var activeStudyTab by remember { mutableStateOf(StudyPanelTab.COMMENTARY) }
    var commentarySource by remember { mutableStateOf(CommentarySource.TOSN) }
    var isStudyPanelExpanded by remember { mutableStateOf(false) }
    var showSourceMenu by remember { mutableStateOf(false) }

    // Note creation dialog
    var noteDraftVerse by remember { mutableStateOf<BibleVerseItem?>(null) }
    var noteDraftTitle by remember { mutableStateOf("") }
    var noteDraftContent by remember { mutableStateOf("") }

    // Text-to-Speech for Audio Playback
    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                isSpeaking = true
            }
            override fun onDone(utteranceId: String?) {
                isSpeaking = false
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                isSpeaking = false
            }
        })
        engine.language = Locale.US
        ttsEngine = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    fun toggleAudioPlayback(verses: List<BibleVerseItem>?) {
        val engine = ttsEngine
        if (engine == null || !ttsReady) {
            Toast.makeText(context, "Preparing voice narration...", Toast.LENGTH_SHORT).show()
            return
        }
        if (isSpeaking) {
            engine.stop()
            isSpeaking = false
        } else if (!verses.isNullOrEmpty()) {
            val fullText = buildString {
                append("${selectedBook.name}, chapter $selectedChapter. ")
                verses.forEach { v ->
                    append("Verse ${v.verse}. ${v.text} ")
                }
            }
            engine.speak(fullText, TextToSpeech.QUEUE_FLUSH, null, "chapter_${selectedBook.name}_$selectedChapter")
            isSpeaking = true
        } else {
            Toast.makeText(context, "Chapter is still loading", Toast.LENGTH_SHORT).show()
        }
    }

    val currentChapterKey = chapterCacheKey(preferences.selectedTranslationId, selectedBook.name, selectedChapter)
    val activeChapterVerses = cachedChapters[currentChapterKey]
        ?: (chapterState as? ChapterUiState.Success)
            ?.takeIf { it.book.name == selectedBook.name && it.chapter == selectedChapter }
            ?.verses

    LaunchedEffect(autoPlayAudioTrigger) {
        if (autoPlayAudioTrigger > 0 && !activeChapterVerses.isNullOrEmpty() && !isSpeaking) {
            toggleAudioPlayback(activeChapterVerses)
        }
    }

    BackHandler(enabled = activeStudyVerse != null || showBookPickerDialog) {
        when {
            showBookPickerDialog -> showBookPickerDialog = false
            activeStudyVerse != null -> activeStudyVerse = null
        }
    }

    // Add / Edit Note Dialog
    noteDraftVerse?.let { verse ->
        AlertDialog(
            onDismissRequest = { noteDraftVerse = null },
            containerColor = paper.surface,
            titleContentColor = paper.primaryText,
            textContentColor = paper.primaryText,
            title = { Text("Note · ${BibleStudyData.abbreviateBook(verse.bookName)} ${verse.chapter}:${verse.verse}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidGlassTextField(
                        value = noteDraftTitle,
                        onValueChange = { noteDraftTitle = it },
                        placeholder = "Note title"
                    )
                    LiquidGlassTextField(
                        value = noteDraftContent,
                        onValueChange = { noteDraftContent = it },
                        placeholder = "Write your personal study note...",
                        singleLine = false
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (noteDraftContent.isNotBlank() || noteDraftTitle.isNotBlank()) {
                            onSaveNote(null, verse.bookName, verse.chapter, verse.verse, noteDraftTitle, noteDraftContent)
                            Toast.makeText(context, "Note saved to Library", Toast.LENGTH_SHORT).show()
                        }
                        noteDraftVerse = null
                    }
                ) {
                    Text("Save Note", color = paper.darkAccent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { noteDraftVerse = null }) {
                    Text("Cancel", color = paper.secondaryText)
                }
            }
        )
    }

    if (showFontSliderDialog) {
        AlertDialog(
            onDismissRequest = { showFontSliderDialog = false },
            containerColor = paper.surface,
            title = { Text("Reading Typography", color = paper.primaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Font size: ${preferences.fontSizeSp.roundToInt()} sp",
                        style = MaterialTheme.typography.titleSmall,
                        color = paper.primaryText
                    )
                    Slider(
                        value = preferences.fontSizeSp,
                        onValueChange = onAdjustFontSize,
                        valueRange = 15f..25f,
                        steps = 4
                    )
                    Text(
                        text = "Thy word is a lamp unto my feet, and a light unto my path.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = ScriptureFontFamily,
                            fontSize = preferences.fontSizeSp.sp,
                            lineHeight = (preferences.fontSizeSp * 1.48f).sp
                        ),
                        color = paper.primaryText
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontSliderDialog = false }) {
                    Text("Done", color = paper.darkAccent, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    val bookmarkedIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }
    val highlightedIds = remember(highlights) { highlights.map { it.id }.toSet() }
    val transShort = remember(preferences.selectedTranslationId) {
        BibleCatalog.translationById(preferences.selectedTranslationId).shortName
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        key(selectedBook.name) {
            val chapterPagerState = rememberPagerState(
                initialPage = (selectedChapter - 1).coerceIn(0, (selectedBook.chapters - 1).coerceAtLeast(0)),
                pageCount = { selectedBook.chapters.coerceAtLeast(1) }
            )

            LaunchedEffect(selectedChapter) {
                val targetPage = (selectedChapter - 1).coerceIn(0, (selectedBook.chapters - 1).coerceAtLeast(0))
                if (chapterPagerState.currentPage != targetPage) {
                    if (reducedMotion || (targetPage - chapterPagerState.currentPage).absoluteValue > 2) {
                        chapterPagerState.scrollToPage(targetPage)
                    } else {
                        chapterPagerState.animateScrollToPage(
                            page = targetPage,
                            animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow)
                        )
                    }
                }
            }

            LaunchedEffect(chapterPagerState, selectedBook.name, preferences.selectedTranslationId) {
                snapshotFlow { chapterPagerState.settledPage }
                    .distinctUntilChanged()
                    .collect { page ->
                        val ch = page + 1
                        if (ch != selectedChapter) {
                            onOpenBookChapter(selectedBook.name, ch, null)
                        } else {
                            onEnsureChapterLoaded(selectedBook, ch)
                            if (ch > 1) onEnsureChapterLoaded(selectedBook, ch - 1)
                            if (ch < selectedBook.chapters) onEnsureChapterLoaded(selectedBook, ch + 1)
                        }
                    }
            }

            val activeChapterDisplay = chapterPagerState.currentPage + 1

            Column(modifier = Modifier.fillMaxSize()) {
                // TOP READER TOOLBAR (1:1 Match with Screenshots 5 & 7)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(paper.surface.copy(alpha = 0.96f))
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            // Book & Chapter Selector Pill
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(paper.secondarySurface)
                                    .clickable { showBookPickerDialog = true }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                                    .testTag("reader_book_chapter_pill"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedBook.name} $activeChapterDisplay",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.5.sp
                                    ),
                                    color = paper.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Select book and chapter",
                                    tint = paper.secondaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Translation Pill
                            Box {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(paper.secondarySurface)
                                        .clickable { showTranslationMenu = true }
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                        .testTag("reader_translation_pill"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = null,
                                        tint = paper.primaryText.copy(alpha = 0.78f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = transShort,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp
                                        ),
                                        color = paper.primaryText
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Select translation",
                                        tint = paper.secondaryText,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showTranslationMenu,
                                    onDismissRequest = { showTranslationMenu = false }
                                ) {
                                    BibleCatalog.translations.forEach { t ->
                                        DropdownMenuItem(
                                            text = { Text("${t.shortName} — ${t.fullName}") },
                                            onClick = {
                                                showTranslationMenu = false
                                                onSelectTranslation(t.id)
                                                onOpenBookChapter(selectedBook.name, activeChapterDisplay, null)
                                            }
                                        )
                                    }
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = { Text("Adjust Text Size (${preferences.fontSizeSp.roundToInt()} sp)") },
                                        leadingIcon = { Icon(Icons.Rounded.FormatSize, contentDescription = null) },
                                        onClick = {
                                            showTranslationMenu = false
                                            showFontSliderDialog = true
                                        }
                                    )
                                }
                            }
                        }

                        // Chapter Prev / Next / Audio Playback controls
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (activeChapterDisplay > 1) {
                                        onOpenBookChapter(selectedBook.name, activeChapterDisplay - 1, null)
                                    }
                                },
                                enabled = activeChapterDisplay > 1,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("reader_prev_chapter")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = "Previous chapter",
                                    tint = if (activeChapterDisplay > 1) paper.primaryText else paper.secondaryText.copy(alpha = 0.4f)
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (activeChapterDisplay < selectedBook.chapters) {
                                        onOpenBookChapter(selectedBook.name, activeChapterDisplay + 1, null)
                                    }
                                },
                                enabled = activeChapterDisplay < selectedBook.chapters,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("reader_next_chapter")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "Next chapter",
                                    tint = if (activeChapterDisplay < selectedBook.chapters) paper.primaryText else paper.secondaryText.copy(alpha = 0.4f)
                                )
                            }

                            IconButton(
                                onClick = { toggleAudioPlayback(activeChapterVerses) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isSpeaking) paper.darkAccent else Color.Transparent)
                                    .testTag("reader_audio_button")
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.Headphones,
                                    contentDescription = if (isSpeaking) "Stop audio reading" else "Listen to chapter",
                                    tint = if (isSpeaking) paper.onDarkAccent else paper.primaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)
                }

                // CHAPTER READING PAGER
                HorizontalPager(
                    state = chapterPagerState,
                    beyondViewportPageCount = 1,
                    flingBehavior = PagerDefaults.flingBehavior(
                        state = chapterPagerState,
                        snapPositionalThreshold = 0.3f
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIndex ->
                    val chapterNum = pageIndex + 1
                    val cacheKey = chapterCacheKey(preferences.selectedTranslationId, selectedBook.name, chapterNum)
                    val scrollKey = "${selectedBook.name}_$chapterNum"
                    val savedPos = scrollPositions[scrollKey]

                    val versesForPage: List<BibleVerseItem>? = cachedChapters[cacheKey]
                        ?: (chapterState as? ChapterUiState.Success)
                            ?.takeIf { it.book.name == selectedBook.name && it.chapter == chapterNum }
                            ?.verses

                    val errorForPage: String? = chapterErrors[cacheKey]
                        ?: (chapterState as? ChapterUiState.Error)
                            ?.takeIf { it.book.name == selectedBook.name && it.chapter == chapterNum }
                            ?.message

                    val listState = rememberLazyListState(
                        initialFirstVisibleItemIndex = savedPos?.first ?: 0,
                        initialFirstVisibleItemScrollOffset = savedPos?.second ?: 0
                    )

                    LaunchedEffect(listState, scrollKey) {
                        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
                            .collect { pos -> scrollPositions[scrollKey] = pos }
                    }

                    LaunchedEffect(chapterNum, preferences.selectedTranslationId) {
                        onEnsureChapterLoaded(selectedBook, chapterNum)
                    }

                    LaunchedEffect(versesForPage, highlightedVerse, chapterNum) {
                        if (versesForPage != null && highlightedVerse != null && chapterNum == selectedChapter) {
                            val idx = versesForPage.indexOfFirst { it.verse == highlightedVerse }
                            if (idx >= 0) {
                                listState.animateScrollToItem(idx)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        when {
                            versesForPage != null -> {
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier
                                        .widthIn(max = 600.dp)
                                        .fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 20.dp,
                                        end = 20.dp,
                                        top = 14.dp,
                                        bottom = 124.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(
                                        items = versesForPage,
                                        key = { "${it.translationId}_${it.bookName}_${it.chapter}_${it.verse}" }
                                    ) { verse ->
                                        val verseId = "${verse.bookName}_${verse.chapter}_${verse.verse}_${verse.translationId}"
                                        val isBookmarked = bookmarkedIds.contains(verseId)
                                        val isUserHighlighted = highlightedIds.contains(verseId)
                                        val isTargetHighlight = chapterNum == selectedChapter && highlightedVerse == verse.verse
                                        val isStudyOpen = activeStudyVerse?.let {
                                            it.bookName == verse.bookName &&
                                                it.chapter == verse.chapter &&
                                                it.verse == verse.verse
                                        } == true

                                        val bgColor by animateColorAsState(
                                            targetValue = when {
                                                isUserHighlighted -> paper.verseHighlightTint
                                                isTargetHighlight || isStudyOpen -> paper.secondarySurface.copy(alpha = 0.65f)
                                                else -> Color.Transparent
                                            },
                                            animationSpec = tween(180),
                                            label = "verse_bg"
                                        )

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(bgColor)
                                                .clickable {
                                                    activeStudyVerse = verse
                                                    if (commentarySource == CommentarySource.AI_STUDY) {
                                                        onRequestAiCommentary(verse)
                                                    }
                                                }
                                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                                .testTag("verse_row_${verse.verse}"),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = buildAnnotatedString {
                                                    withStyle(
                                                        SpanStyle(
                                                            fontFamily = AppSansFontFamily,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = paper.secondaryText,
                                                            baselineShift = BaselineShift.Superscript
                                                        )
                                                    ) {
                                                        append("${verse.verse} ")
                                                    }
                                                    withStyle(
                                                        SpanStyle(
                                                            fontFamily = ScriptureFontFamily,
                                                            fontSize = (preferences.fontSizeSp + 1.5f).sp,
                                                            color = paper.primaryText
                                                        )
                                                    ) {
                                                        append(verse.text)
                                                    }
                                                },
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    lineHeight = ((preferences.fontSizeSp + 1.5f) * 1.58f).sp
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )

                                            if (isBookmarked) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(
                                                    imageVector = Icons.Rounded.Bookmark,
                                                    contentDescription = "Bookmarked verse",
                                                    tint = paper.darkAccent,
                                                    modifier = Modifier
                                                        .padding(top = 6.dp)
                                                        .size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            errorForPage != null -> {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 520.dp)
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    PaperCard(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Text(
                                                text = errorForPage,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = paper.primaryText
                                            )
                                            LiquidGlassButton(
                                                text = "Retry",
                                                onClick = { onOpenBookChapter(selectedBook.name, chapterNum, null) },
                                                leadingIcon = Icons.Rounded.Refresh,
                                                accentGradient = true
                                            )
                                        }
                                    }
                                }
                            }

                            else -> {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 600.dp)
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    repeat(7) {
                                        LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.95f), height = 18.dp)
                                        LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.78f), height = 18.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // FLOATING COMMENTARY & CROSS-REFS MODAL OVER DIMMED SCRIPTURE (Screenshots 5 & 7)
        AnimatedVisibility(
            visible = activeStudyVerse != null,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.96f, animationSpec = tween(200)),
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.96f, animationSpec = tween(150))
        ) {
            activeStudyVerse?.let { verse ->
                val verseId = "${verse.bookName}_${verse.chapter}_${verse.verse}_${verse.translationId}"
                val isBookmarked = bookmarkedIds.contains(verseId)
                val isHighlighted = highlightedIds.contains(verseId)
                val panelHeight by animateDpAsState(
                    targetValue = if (isStudyPanelExpanded) 520.dp else 400.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "study_panel_height"
                )
                val commentary = remember(verse.bookName, verse.chapter, verse.verse) {
                    BibleStudyData.getCommentary(verse.bookName, verse.chapter, verse.verse)
                }
                val (crossRefTotalCount, crossRefs) = remember(verse.bookName, verse.chapter, verse.verse) {
                    BibleStudyData.getCrossReferences(verse.bookName, verse.chapter, verse.verse)
                }
                val matchingNotes = remember(notes, verse) {
                    notes.filter {
                        it.bookName.equals(verse.bookName, ignoreCase = true) &&
                            it.chapter == verse.chapter &&
                            (it.verse == null || it.verse == verse.verse)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { activeStudyVerse = null }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    PaperCard(
                        shape = RoundedCornerShape(24.dp),
                        containerColor = paper.surface,
                        borderColor = paper.border.copy(alpha = 0.28f),
                        borderWidth = 0.85.dp,
                        elevation = 18.dp,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(panelHeight)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                            .testTag("floating_study_modal")
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Modal Header: "2Ch 24:9  KJV"   [Expand] [Close]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 10.dp, top = 10.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${BibleStudyData.abbreviateBook(verse.bookName)} ${verse.chapter}:${verse.verse}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.5.sp
                                        ),
                                        color = paper.primaryText
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = verse.translationId.uppercase(),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.5.sp
                                        ),
                                        color = paper.secondaryText
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { isStudyPanelExpanded = !isStudyPanelExpanded },
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isStudyPanelExpanded) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                                            contentDescription = "Expand or collapse panel",
                                            tint = paper.secondaryText,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { activeStudyVerse = null },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("close_study_modal")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Close commentary",
                                            tint = paper.secondaryText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)

                            // Segmented Tab Control: COMMENTARY | CROSS-REFS
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(paper.secondarySurface)
                                    .padding(3.dp)
                            ) {
                                StudyPanelTab.entries.forEach { tab ->
                                    val selected = activeStudyTab == tab
                                    val tabLabel = if (tab == StudyPanelTab.COMMENTARY) "COMMENTARY" else "CROSS-REFS"
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(
                                                if (selected) {
                                                    Modifier
                                                        .shadow(2.dp, RoundedCornerShape(10.dp))
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(paper.surface)
                                                } else {
                                                    Modifier.clip(RoundedCornerShape(10.dp))
                                                }
                                            )
                                            .clickable { activeStudyTab = tab }
                                            .padding(vertical = 8.dp)
                                            .testTag("study_tab_${tab.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tabLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                letterSpacing = 1.1.sp,
                                                fontSize = 11.5.sp
                                            ),
                                            color = if (selected) paper.primaryText else paper.secondaryText
                                        )
                                    }
                                }
                            }

                            // Scrollable Middle Content
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                when (activeStudyTab) {
                                    StudyPanelTab.COMMENTARY -> {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 16.dp)
                                        ) {
                                            // Source dropdown pill ("TOSN ⌄") + quick Bookmark/Highlight/Note/Share icons
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box {
                                                    Row(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(50))
                                                            .background(paper.secondarySurface)
                                                            .clickable { showSourceMenu = true }
                                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                                            .testTag("commentary_source_pill"),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = commentarySource.shortLabel,
                                                            style = MaterialTheme.typography.labelMedium.copy(
                                                                fontWeight = FontWeight.SemiBold
                                                            ),
                                                            color = paper.primaryText
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Icon(
                                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                                            contentDescription = "Choose study note source",
                                                            tint = paper.secondaryText,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }

                                                    DropdownMenu(
                                                        expanded = showSourceMenu,
                                                        onDismissRequest = { showSourceMenu = false }
                                                    ) {
                                                        CommentarySource.entries.forEach { src ->
                                                            DropdownMenuItem(
                                                                text = { Text(src.shortLabel) },
                                                                onClick = {
                                                                    showSourceMenu = false
                                                                    commentarySource = src
                                                                    if (src == CommentarySource.AI_STUDY) {
                                                                        onRequestAiCommentary(verse)
                                                                    }
                                                                }
                                                            )
                                                        }
                                                    }
                                                }

                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = { onToggleHighlight(verse) },
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .testTag("verse_highlight_action")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Highlight,
                                                            contentDescription = "Highlight verse",
                                                            tint = if (isHighlighted) paper.primaryText else paper.secondaryText,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = { onToggleBookmark(verse) },
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .testTag("verse_bookmark_action")
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                            contentDescription = "Bookmark verse",
                                                            tint = if (isBookmarked) paper.primaryText else paper.secondaryText,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            noteDraftVerse = verse
                                                            noteDraftTitle = "${verse.bookName} ${verse.chapter}:${verse.verse}"
                                                            noteDraftContent = ""
                                                        },
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .testTag("verse_note_action")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.EditNote,
                                                            contentDescription = "Add personal note",
                                                            tint = paper.secondaryText,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            val shareText = "“${verse.text}” — ${verse.bookName} ${verse.chapter}:${verse.verse} (${verse.translationId.uppercase()})"
                                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                            clipboard.setPrimaryClip(ClipData.newPlainText("Verse", shareText))
                                                            Toast.makeText(context, "Verse copied", Toast.LENGTH_SHORT).show()
                                                        },
                                                        modifier = Modifier.size(34.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.ContentCopy,
                                                            contentDescription = "Copy verse",
                                                            tint = paper.secondaryText,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            val shareText = "“${verse.text}” — ${verse.bookName} ${verse.chapter}:${verse.verse} (${verse.translationId.uppercase()})"
                                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                                type = "text/plain"
                                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                                            }
                                                            context.startActivity(Intent.createChooser(intent, "Share Verse"))
                                                        },
                                                        modifier = Modifier.size(34.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Share,
                                                            contentDescription = "Share verse",
                                                            tint = paper.secondaryText,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            val eyebrowTitle = when (commentarySource) {
                                                CommentarySource.TOSN -> commentary.sectionTitle
                                                CommentarySource.AI_STUDY -> "AI STUDY INSIGHT"
                                                CommentarySource.MY_NOTES -> "PERSONAL NOTES (${matchingNotes.size})"
                                            }

                                            Text(
                                                text = eyebrowTitle,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    letterSpacing = 1.6.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 11.sp
                                                ),
                                                color = paper.secondaryText
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                                    .verticalScroll(rememberScrollState())
                                                    .padding(bottom = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                when (commentarySource) {
                                                    CommentarySource.TOSN -> {
                                                        Text(
                                                            text = commentary.noteBody,
                                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                                fontFamily = ScriptureFontFamily,
                                                                fontSize = 15.sp,
                                                                lineHeight = 23.sp
                                                            ),
                                                            color = paper.primaryText
                                                        )
                                                    }

                                                    CommentarySource.AI_STUDY -> {
                                                        val aiKey = "${verse.bookName}_${verse.chapter}_${verse.verse}_${verse.translationId}"
                                                        val aiText = verseAiCommentary[aiKey]
                                                        val isLoadingAi = loadingAiCommentaryKeys.contains(aiKey)
                                                        if (isLoadingAi && aiText == null) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                CircularProgressIndicator(
                                                                    modifier = Modifier.size(16.dp),
                                                                    strokeWidth = 2.dp,
                                                                    color = paper.darkAccent
                                                                )
                                                                Spacer(modifier = Modifier.width(8.dp))
                                                                Text(
                                                                    text = "Preparing study insight...",
                                                                    style = MaterialTheme.typography.bodyMedium,
                                                                    color = paper.secondaryText
                                                                )
                                                            }
                                                        } else {
                                                            Text(
                                                                text = aiText ?: commentary.noteBody,
                                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                                    fontFamily = ScriptureFontFamily,
                                                                    fontSize = 15.sp,
                                                                    lineHeight = 23.sp
                                                                ),
                                                                color = paper.primaryText
                                                            )
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            LiquidGlassChip(
                                                                label = "Ask AI Follow-up",
                                                                selected = true,
                                                                icon = Icons.Rounded.AutoAwesome,
                                                                onClick = {
                                                                    activeStudyVerse = null
                                                                    onAskAiAboutVerse(verse)
                                                                }
                                                            )
                                                        }
                                                    }

                                                    CommentarySource.MY_NOTES -> {
                                                        if (matchingNotes.isEmpty()) {
                                                            Text(
                                                                text = "No personal notes for this verse yet. Tap the note icon above to record your reflections.",
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = paper.secondaryText
                                                            )
                                                        } else {
                                                            matchingNotes.forEach { n ->
                                                                Column(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .clip(RoundedCornerShape(12.dp))
                                                                        .background(paper.secondarySurface.copy(alpha = 0.6f))
                                                                        .padding(10.dp)
                                                                ) {
                                                                    Text(
                                                                        text = n.title,
                                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                                        color = paper.primaryText
                                                                    )
                                                                    Spacer(modifier = Modifier.height(2.dp))
                                                                    Text(
                                                                        text = n.content,
                                                                        style = MaterialTheme.typography.bodySmall,
                                                                        color = paper.primaryText
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    StudyPanelTab.CROSS_REFS -> {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 16.dp)
                                        ) {
                                            Text(
                                                text = "$crossRefTotalCount REFERENCES",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    letterSpacing = 1.6.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 11.sp
                                                ),
                                                color = paper.secondaryText
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))

                                            LazyColumn(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                                contentPadding = PaddingValues(bottom = 8.dp)
                                            ) {
                                                items(crossRefs, key = { it.referenceLabel }) { ref ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .clickable {
                                                                activeStudyVerse = null
                                                                onOpenBookChapter(ref.bookName, ref.chapter, ref.verseStart)
                                                            }
                                                            .padding(vertical = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(50))
                                                                .background(paper.secondarySurface)
                                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                                        ) {
                                                            Text(
                                                                text = ref.referenceLabel,
                                                                style = MaterialTheme.typography.labelMedium.copy(
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    fontSize = 12.sp
                                                                ),
                                                                color = paper.primaryText
                                                            )
                                                        }
                                                        Spacer(modifier = Modifier.width(10.dp))
                                                        Text(
                                                            text = ref.previewText,
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontSize = 14.sp
                                                            ),
                                                            color = paper.primaryText.copy(alpha = 0.85f),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Fixed Attribution Footer (1:1 Match with Screenshots 5 & 7)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)
                                Text(
                                    text = stringResource(R.string.commentary_attribution),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        lineHeight = 15.5.sp,
                                        letterSpacing = 0.1.sp
                                    ),
                                    color = paper.secondaryText,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // BOOK & CHAPTER PICKER MODAL SHEET
        AnimatedVisibility(
            visible = showBookPickerDialog,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            BookChapterPickerOverlay(
                initialBook = selectedBook,
                initialChapter = selectedChapter,
                onSelectBookChapter = { book, chapter ->
                    showBookPickerDialog = false
                    onOpenBookChapter(book.name, chapter, null)
                },
                onDownloadBook = onDownloadBook,
                onDismiss = { showBookPickerDialog = false }
            )
        }
    }
}

@Composable
fun BookChapterPickerOverlay(
    initialBook: BibleBook,
    initialChapter: Int,
    onSelectBookChapter: (BibleBook, Int) -> Unit,
    onDownloadBook: ((BibleBook) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val paper = LocalPaperPalette.current
    var pickerTestament by remember(initialBook) { mutableStateOf(initialBook.testament) }
    var focusedBook by remember(initialBook) { mutableStateOf<BibleBook?>(null) }
    var filterText by remember { mutableStateOf("") }

    BackHandler(onBack = {
        if (focusedBook != null) focusedBook = null else onDismiss()
    })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        PaperCard(
            shape = RoundedCornerShape(24.dp),
            containerColor = paper.surface,
            borderColor = paper.border.copy(alpha = 0.32f),
            elevation = 18.dp,
            contentPadding = PaddingValues(18.dp),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.78f)
                .padding(horizontal = 16.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            val activeBook = focusedBook
            if (activeBook == null) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Book",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = paper.primaryText
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = paper.secondaryText)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LiquidGlassTextField(
                        value = filterText,
                        onValueChange = { filterText = it },
                        placeholder = "Filter books (e.g. John, Psalms)..."
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidGlassChip(
                            label = "Old Testament (39)",
                            selected = pickerTestament == Testament.OLD,
                            onClick = { pickerTestament = Testament.OLD },
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassChip(
                            label = "New Testament (27)",
                            selected = pickerTestament == Testament.NEW,
                            onClick = { pickerTestament = Testament.NEW },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val books = remember(pickerTestament, filterText) {
                        val base = if (filterText.isBlank()) {
                            if (pickerTestament == Testament.OLD) BibleCatalog.oldTestamentBooks else BibleCatalog.newTestamentBooks
                        } else {
                            BibleCatalog.allBooks.filter {
                                it.name.contains(filterText.trim(), ignoreCase = true)
                            }
                        }
                        base
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(books, key = { it.number }) { book ->
                            val isCurrent = book.name == initialBook.name
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCurrent) paper.activeNav else paper.card)
                                    .border(
                                        0.75.dp,
                                        paper.subtleBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { focusedBook = book }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = book.name,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = paper.primaryText
                                    )
                                    Text(
                                        text = book.category,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = paper.secondaryText
                                    )
                                }
                                Text(
                                    text = "${book.chapters} ch ›",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = paper.secondaryText
                                )
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { focusedBook = null }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to books",
                                    tint = paper.primaryText
                                )
                            }
                            Column {
                                Text(
                                    text = activeBook.name,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = paper.primaryText
                                )
                                Text(
                                    text = "Select Chapter (1–${activeBook.chapters})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = paper.secondaryText
                                )
                            }
                        }

                        if (onDownloadBook != null) {
                            LiquidGlassChip(
                                label = "Offline",
                                selected = true,
                                icon = Icons.Rounded.CloudDownload,
                                onClick = { onDownloadBook(activeBook) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val chapters = (1..activeBook.chapters).toList()
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 62.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(chapters) { ch ->
                            val isSelected = activeBook.name == initialBook.name && ch == initialChapter
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) paper.darkAccent else paper.secondarySurface)
                                    .clickable { onSelectBookChapter(activeBook, ch) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$ch",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) paper.onDarkAccent else paper.primaryText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
