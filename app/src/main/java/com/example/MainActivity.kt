package com.example

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ai.configureAppCheck
import com.example.data.bible.BibleVerseItem
import com.example.data.network.NetworkMode
import com.example.data.sync.DownloadPackState
import com.example.di.HolyWordContainer
import com.example.notifications.DailyVerseNotificationHelper
import com.example.ui.components.LiquidGlassNetworkIndicator
import com.example.ui.components.PaperBackground
import com.example.ui.screens.AdminPanelSheet
import com.example.ui.screens.AdminPasswordDialog
import com.example.ui.screens.BibleAssistantScreen
import com.example.ui.screens.BibleLibraryScreen
import com.example.ui.screens.BibleSubView
import com.example.ui.screens.BookmarksLibraryScreen
import com.example.ui.screens.DailyGospelScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.OfflineHubSection
import com.example.ui.screens.OfflineHubSheet
import com.example.ui.screens.ProfileGlassSheet
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.HolyWordTheme
import com.example.ui.theme.LocalPaperPalette
import com.example.ui.theme.LocalReducedMotion
import com.example.viewmodel.AdminDailyVerseOverride
import com.example.viewmodel.AppEntryState
import com.example.viewmodel.BibleAssistantViewModel
import com.example.viewmodel.BibleLibraryViewModel
import com.example.viewmodel.ChapterUiState
import com.example.viewmodel.DailyDevotionalViewModel
import com.example.viewmodel.DailyVerseUiState
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.chapterCacheKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

object AppRoutes {
    const val DASHBOARD = "dashboard"
    const val BIBLE = "bible"
    const val SEARCH = "search"
    const val BOOKMARKS = "bookmarks"
    const val SETTINGS = "settings"
}

private data class NotificationDeepLink(
    val bookName: String,
    val chapter: Int,
    val verse: Int?
)

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { HolyWordContainer(applicationContext) }
    private val pendingNotificationLink = MutableStateFlow<NotificationDeepLink?>(null)

    private fun extractNotificationLink(intent: Intent?): NotificationDeepLink? {
        val book = intent?.getStringExtra(DailyVerseNotificationHelper.EXTRA_OPEN_BOOK) ?: return null
        val chapter = intent.getIntExtra(DailyVerseNotificationHelper.EXTRA_OPEN_CHAPTER, 1)
        val verse = intent.getIntExtra(DailyVerseNotificationHelper.EXTRA_OPEN_VERSE, 1)
        return NotificationDeepLink(bookName = book, chapter = chapter, verse = verse)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractNotificationLink(intent)?.let { pendingNotificationLink.value = it }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)
        extractNotificationLink(intent)?.let { pendingNotificationLink.value = it }

        enableEdgeToEdge()

        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(
                    appContainer.preferencesRepository,
                    appContainer.bibleRepository,
                    appContainer.connectivityMonitor,
                    appContainer.syncManager
                )
            )
            val entryState by mainViewModel.entryState.collectAsStateWithLifecycle()
            val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
            val statusMessage by mainViewModel.statusMessage.collectAsStateWithLifecycle()
            val deepLink by pendingNotificationLink.collectAsStateWithLifecycle()
            val context = LocalContext.current

            LaunchedEffect(statusMessage) {
                if (!statusMessage.isNullOrBlank()) {
                    Toast.makeText(context, statusMessage, Toast.LENGTH_SHORT).show()
                    mainViewModel.clearStatusMessage()
                }
            }

            LaunchedEffect(
                preferences.notificationsEnabled,
                preferences.dailyVerseHour,
                preferences.dailyVerseMinute
            ) {
                DailyVerseNotificationHelper.scheduleDailyReminder(
                    context = context.applicationContext,
                    enabled = preferences.notificationsEnabled,
                    hour = preferences.dailyVerseHour,
                    minute = preferences.dailyVerseMinute
                )
            }

            HolyWordTheme(themeVariant = preferences.readerThemeVariant) {
                val reducedMotion = LocalReducedMotion.current
                AnimatedContent(
                    targetState = entryState,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(120)) togetherWith fadeOut(tween(120))
                        } else {
                            (fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                                scaleIn(initialScale = 0.97f, animationSpec = tween(340))) togetherWith
                                (fadeOut(tween(220)) + scaleOut(targetScale = 1.02f, animationSpec = tween(220)))
                        }
                    },
                    contentKey = { it::class },
                    label = "app_entry_transition"
                ) { state ->
                    when (state) {
                        is AppEntryState.Loading -> {
                            PaperBackground {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }

                        is AppEntryState.NeedsName -> {
                            LoginScreen(
                                onEnterName = { name -> mainViewModel.submitName(name) }
                            )
                        }

                        is AppEntryState.Authenticated -> {
                            HolyWordAppShell(
                                appContainer = appContainer,
                                mainViewModel = mainViewModel,
                                pendingDeepLink = deepLink,
                                onConsumeDeepLink = { pendingNotificationLink.value = null }
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun HolyWordAppShell(
    appContainer: HolyWordContainer,
    mainViewModel: MainViewModel,
    pendingDeepLink: NotificationDeepLink?,
    onConsumeDeepLink: () -> Unit
) {
    val preferences by mainViewModel.preferences.collectAsStateWithLifecycle()
    val paper = LocalPaperPalette.current
    val reducedMotion = LocalReducedMotion.current
    val scope = rememberCoroutineScope()

    val connectivitySnapshot by mainViewModel.connectivitySnapshot.collectAsStateWithLifecycle()
    val downloadState by mainViewModel.downloadState.collectAsStateWithLifecycle()
    val cachedChapterCount by mainViewModel.cachedChapterCount.collectAsStateWithLifecycle()
    val pendingSyncCount by mainViewModel.pendingSyncCount.collectAsStateWithLifecycle()

    val devotionalViewModel: DailyDevotionalViewModel = viewModel(
        factory = DailyDevotionalViewModel.Factory(
            appContainer.bibleRepository,
            appContainer.aiRepository,
            appContainer.connectivityMonitor
        )
    )
    val bibleViewModel: BibleLibraryViewModel = viewModel(
        factory = BibleLibraryViewModel.Factory(
            appContainer.bibleRepository,
            appContainer.connectivityMonitor,
            appContainer.aiRepository
        )
    )
    val assistantViewModel: BibleAssistantViewModel = viewModel(
        factory = BibleAssistantViewModel.Factory(
            appContainer.aiRepository,
            appContainer.offlineAssistantEngine,
            appContainer.bibleRepository,
            appContainer.connectivityMonitor
        )
    )

    val verseState by devotionalViewModel.verseState.collectAsStateWithLifecycle()
    val gospelState by devotionalViewModel.gospelState.collectAsStateWithLifecycle()
    val selectedTestament by bibleViewModel.selectedTestament.collectAsStateWithLifecycle()
    val selectedBook by bibleViewModel.selectedBook.collectAsStateWithLifecycle()
    val selectedChapter by bibleViewModel.selectedChapter.collectAsStateWithLifecycle()
    val highlightedVerse by bibleViewModel.highlightedVerse.collectAsStateWithLifecycle()
    val chapterState by bibleViewModel.chapterState.collectAsStateWithLifecycle()
    val cachedChapters by bibleViewModel.cachedChapters.collectAsStateWithLifecycle()
    val chapterErrors by bibleViewModel.chapterErrors.collectAsStateWithLifecycle()
    val searchQuery by bibleViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchState by bibleViewModel.searchState.collectAsStateWithLifecycle()
    val bookmarks by bibleViewModel.bookmarks.collectAsStateWithLifecycle()
    val highlights by bibleViewModel.highlights.collectAsStateWithLifecycle()
    val history by bibleViewModel.history.collectAsStateWithLifecycle()
    val notes by bibleViewModel.notes.collectAsStateWithLifecycle()
    val verseAiCommentary by bibleViewModel.verseAiCommentary.collectAsStateWithLifecycle()
    val loadingAiCommentaryKeys by bibleViewModel.loadingAiCommentaryKeys.collectAsStateWithLifecycle()
    val chatMessages by assistantViewModel.messages.collectAsStateWithLifecycle()
    val isGeneratingChat by assistantViewModel.isGenerating.collectAsStateWithLifecycle()
    val savedAnswers by assistantViewModel.savedAnswers.collectAsStateWithLifecycle()

    var bibleSubView by rememberSaveable { mutableStateOf(BibleSubView.READER) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showOfflineHub by remember { mutableStateOf(false) }
    var offlineHubSection by remember { mutableStateOf(OfflineHubSection.CONNECTIVITY) }
    var showDailyGospel by rememberSaveable { mutableStateOf(false) }
    var showAssistant by rememberSaveable { mutableStateOf(false) }
    var showAdminPasswordDialog by remember { mutableStateOf(false) }
    var showAdminPanel by rememberSaveable { mutableStateOf(false) }
    var autoPlayAudioTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(
        preferences.adminDailyVerseRef,
        preferences.adminDailyVerseBook,
        preferences.adminDailyVerseChapter,
        preferences.adminDailyVerseNumber,
        preferences.adminDailyVerseText,
        preferences.selectedTranslationId,
        preferences.languagePreference
    ) {
        val override = if (preferences.adminDailyVerseRef.isNotBlank() && preferences.adminDailyVerseText.isNotBlank()) {
            AdminDailyVerseOverride(
                reference = preferences.adminDailyVerseRef,
                bookName = preferences.adminDailyVerseBook,
                chapter = preferences.adminDailyVerseChapter,
                verseStart = preferences.adminDailyVerseNumber,
                scriptureText = preferences.adminDailyVerseText
            )
        } else {
            null
        }
        devotionalViewModel.syncAdminVerseOverride(
            override = override,
            translationId = preferences.selectedTranslationId,
            language = preferences.languagePreference
        )
    }

    LaunchedEffect(preferences.selectedTranslationId, preferences.languagePreference) {
        devotionalViewModel.ensureLoaded(
            translationId = preferences.selectedTranslationId,
            language = preferences.languagePreference
        )
        if (chapterState is ChapterUiState.Idle) {
            bibleViewModel.openBookChapter(
                bookName = preferences.lastReadBook,
                chapter = preferences.lastReadChapter,
                translationId = preferences.selectedTranslationId,
                highlightVerse = preferences.lastReadVerse
            )
        }
    }

    val tabs = remember {
        listOf(
            NavTab(
                route = AppRoutes.DASHBOARD,
                label = "Home",
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_home"
            ),
            NavTab(
                route = AppRoutes.BIBLE,
                label = "Bible",
                selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
                unselectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
                testTag = "nav_bible"
            ),
            NavTab(
                route = AppRoutes.SEARCH,
                label = "Search",
                selectedIcon = Icons.Rounded.Search,
                unselectedIcon = Icons.Rounded.Search,
                testTag = "nav_search"
            ),
            NavTab(
                route = AppRoutes.BOOKMARKS,
                label = "Bookmarks",
                selectedIcon = Icons.Rounded.Bookmark,
                unselectedIcon = Icons.Outlined.BookmarkBorder,
                testTag = "nav_bookmarks"
            ),
            NavTab(
                route = AppRoutes.SETTINGS,
                label = "Settings",
                selectedIcon = Icons.Rounded.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                testTag = "nav_settings"
            )
        )
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })

    fun navigateToTab(route: String) {
        val targetIndex = tabs.indexOfFirst { it.route == route }.coerceAtLeast(0)
        scope.launch {
            if (reducedMotion || (targetIndex - pagerState.currentPage).absoluteValue > 2) {
                pagerState.scrollToPage(targetIndex)
            } else {
                pagerState.animateScrollToPage(
                    page = targetIndex,
                    animationSpec = spring(
                        dampingRatio = 0.88f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
        }
    }

    fun openPassageInReader(bookName: String, chapter: Int, verse: Int? = null) {
        bibleViewModel.openBookChapter(
            bookName = bookName,
            chapter = chapter,
            translationId = preferences.selectedTranslationId,
            highlightVerse = verse
        )
        mainViewModel.setLastReadPosition(bookName, chapter, verse ?: 1)
        bibleSubView = BibleSubView.READER
        navigateToTab(AppRoutes.BIBLE)
    }

    LaunchedEffect(pendingDeepLink) {
        val link = pendingDeepLink ?: return@LaunchedEffect
        openPassageInReader(link.bookName, link.chapter, link.verse)
        onConsumeDeepLink()
    }

    BackHandler(
        enabled = !showDailyGospel &&
            !showAssistant &&
            !showAdminPanel &&
            !showProfileSheet &&
            !showOfflineHub &&
            pagerState.currentPage != 0
    ) {
        navigateToTab(AppRoutes.DASHBOARD)
    }

    val isOverlayOpen = showProfileSheet || showOfflineHub || showAdminPasswordDialog

    val backdropBlurDp by animateDpAsState(
        targetValue = if (isOverlayOpen && !reducedMotion) 12.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "modal_backdrop_blur"
    )
    val backdropScale by animateFloatAsState(
        targetValue = if (isOverlayOpen && !reducedMotion) 0.972f else 1f,
        animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
        label = "modal_backdrop_scale"
    )

    val dailyVerseData = (verseState as? DailyVerseUiState.Success)?.data
    val isDailyVerseBookmarked = remember(dailyVerseData, bookmarks, preferences.selectedTranslationId) {
        if (dailyVerseData == null) {
            false
        } else {
            val expectedId = "${dailyVerseData.bookName}_${dailyVerseData.chapter}_${dailyVerseData.verseStart}_${preferences.selectedTranslationId}"
            bookmarks.any {
                it.id == expectedId ||
                    (it.bookName.equals(dailyVerseData.bookName, ignoreCase = true) &&
                        it.chapter == dailyVerseData.chapter &&
                        it.verse == dailyVerseData.verseStart)
            }
        }
    }

    val continueCacheKey = chapterCacheKey(
        preferences.selectedTranslationId,
        preferences.lastReadBook,
        preferences.lastReadChapter
    )
    val continueVersePreview = remember(cachedChapters, continueCacheKey, preferences.lastReadVerse) {
        cachedChapters[continueCacheKey]
            ?.firstOrNull { it.verse == preferences.lastReadVerse }
            ?.text
    }

    val showConnectivityBanner = connectivitySnapshot.mode != NetworkMode.ONLINE ||
        downloadState is DownloadPackState.Downloading ||
        pendingSyncCount > 0

    PaperBackground {
        val shellModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = backdropScale
                scaleY = backdropScale
            }
            .then(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && backdropBlurDp > 0.5.dp) {
                    Modifier.blur(backdropBlurDp)
                } else {
                    Modifier
                }
            )

        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = shellModifier
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                AnimatedVisibility(visible = showConnectivityBanner) {
                    LiquidGlassNetworkIndicator(
                        snapshot = connectivitySnapshot,
                        downloadState = downloadState,
                        cachedChapterCount = cachedChapterCount,
                        pendingSyncCount = pendingSyncCount,
                        onClick = {
                            offlineHubSection = OfflineHubSection.CONNECTIVITY
                            showOfflineHub = true
                        }
                    )
                }

                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    userScrollEnabled = pagerState.currentPage != 1,
                    flingBehavior = PagerDefaults.flingBehavior(
                        state = pagerState,
                        snapPositionalThreshold = 0.35f
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIndex ->
                    val pageModifier = if (reducedMotion) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val pageOffset = ((pagerState.currentPage - pageIndex) +
                                    pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                                val scale = 1f - (0.03f * pageOffset)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (0.18f * pageOffset)
                            }
                    }

                    Box(modifier = pageModifier) {
                        when (pageIndex) {
                            0 -> DashboardScreen(
                                preferences = preferences,
                                verseState = verseState,
                                isDailyVerseBookmarked = isDailyVerseBookmarked,
                                continueVersePreview = continueVersePreview,
                                cachedChapterCount = cachedChapterCount,
                                pendingSyncCount = pendingSyncCount,
                                onToggleDailyVerseBookmark = { verseItem: BibleVerseItem ->
                                    bibleViewModel.toggleBookmark(verseItem)
                                },
                                onShuffleDailyVerse = {
                                    devotionalViewModel.shuffleDailyVerse(
                                        translationId = preferences.selectedTranslationId,
                                        language = preferences.languagePreference
                                    )
                                },
                                onOpenDailyVerseInReader = { book, chapter, verse ->
                                    openPassageInReader(book, chapter, verse)
                                },
                                onContinueReading = {
                                    openPassageInReader(
                                        bookName = preferences.lastReadBook,
                                        chapter = preferences.lastReadChapter,
                                        verse = preferences.lastReadVerse
                                    )
                                },
                                onRandomChapter = {
                                    val (book, ch) = bibleViewModel.openRandomChapter(preferences.selectedTranslationId)
                                    mainViewModel.setLastReadPosition(book, ch, 1)
                                    bibleSubView = BibleSubView.READER
                                    navigateToTab(AppRoutes.BIBLE)
                                },
                                onOpenTranslationGallery = {
                                    offlineHubSection = OfflineHubSection.DOWNLOADS
                                    showOfflineHub = true
                                },
                                onOpenAudioBooks = {
                                    bibleViewModel.ensureChapterLoaded(
                                        book = selectedBook,
                                        chapter = selectedChapter,
                                        translationId = preferences.selectedTranslationId
                                    )
                                    bibleSubView = BibleSubView.READER
                                    navigateToTab(AppRoutes.BIBLE)
                                    autoPlayAudioTrigger += 1
                                },
                                onOpenPremiumBooks = {
                                    showDailyGospel = true
                                },
                                onOpenDailyGospel = {
                                    showDailyGospel = true
                                },
                                onOpenAssistant = {
                                    showAssistant = true
                                },
                                onOpenOfflineHub = {
                                    offlineHubSection = OfflineHubSection.CONNECTIVITY
                                    showOfflineHub = true
                                },
                                onOpenProfile = {
                                    showProfileSheet = true
                                },
                                onRetryVerse = {
                                    devotionalViewModel.loadDailyVerse(
                                        translationId = preferences.selectedTranslationId,
                                        language = preferences.languagePreference,
                                        forceRefreshAi = true
                                    )
                                }
                            )

                            1 -> BibleLibraryScreen(
                                subView = bibleSubView,
                                onSubViewChange = { bibleSubView = it },
                                selectedTestament = selectedTestament,
                                onSelectTestament = { bibleViewModel.selectTestament(it) },
                                selectedBook = selectedBook,
                                selectedChapter = selectedChapter,
                                highlightedVerse = highlightedVerse,
                                chapterState = chapterState,
                                cachedChapters = cachedChapters,
                                chapterErrors = chapterErrors,
                                searchQuery = searchQuery,
                                searchState = searchState,
                                bookmarks = bookmarks,
                                highlights = highlights,
                                history = history,
                                notes = notes,
                                verseAiCommentary = verseAiCommentary,
                                loadingAiCommentaryKeys = loadingAiCommentaryKeys,
                                preferences = preferences,
                                autoPlayAudioTrigger = autoPlayAudioTrigger,
                                onSearchQueryChange = { q ->
                                    bibleViewModel.updateSearchQuery(q, preferences.selectedTranslationId)
                                },
                                onOpenBookChapter = { bookName, chapter, verse ->
                                    openPassageInReader(bookName, chapter, verse)
                                },
                                onEnsureChapterLoaded = { book, chapter ->
                                    bibleViewModel.ensureChapterLoaded(
                                        book = book,
                                        chapter = chapter,
                                        translationId = preferences.selectedTranslationId
                                    )
                                },
                                onToggleBookmark = { verse -> bibleViewModel.toggleBookmark(verse) },
                                onToggleHighlight = { verse -> bibleViewModel.toggleHighlight(verse) },
                                onRemoveBookmark = { id -> bibleViewModel.removeBookmark(id) },
                                onSaveNote = { id, bookName, chapter, verse, title, content ->
                                    bibleViewModel.savePersonalNote(
                                        id = id,
                                        bookName = bookName,
                                        chapter = chapter,
                                        verse = verse,
                                        title = title,
                                        content = content,
                                        translationId = preferences.selectedTranslationId
                                    )
                                },
                                onDeleteNote = { id -> bibleViewModel.deletePersonalNote(id) },
                                onDownloadBook = { book -> mainViewModel.startBookDownload(book) },
                                onOpenOfflineHub = {
                                    offlineHubSection = OfflineHubSection.DOWNLOADS
                                    showOfflineHub = true
                                },
                                onSelectTranslation = { id ->
                                    mainViewModel.setTranslation(id)
                                    devotionalViewModel.loadDailyVerse(id, preferences.languagePreference)
                                    devotionalViewModel.loadDailyGospel(id, preferences.languagePreference)
                                },
                                onAdjustFontSize = { size -> mainViewModel.setFontSizeSp(size) },
                                onRequestAiCommentary = { verse ->
                                    bibleViewModel.requestVerseAiCommentary(verse, preferences.languagePreference)
                                },
                                onAskAiAboutVerse = { verse ->
                                    val prompt = "What does ${verse.bookName} ${verse.chapter}:${verse.verse} mean? Verse (${verse.translationId.uppercase()}): \"${verse.text}\""
                                    assistantViewModel.sendMessage(prompt, preferences.languagePreference)
                                    showAssistant = true
                                }
                            )

                            2 -> SearchScreen(
                                searchQuery = searchQuery,
                                searchState = searchState,
                                selectedBook = selectedBook,
                                selectedChapter = selectedChapter,
                                preferences = preferences,
                                onSearchQueryChange = { q ->
                                    bibleViewModel.updateSearchQuery(q, preferences.selectedTranslationId)
                                },
                                onSelectTranslation = { id ->
                                    mainViewModel.setTranslation(id)
                                    bibleViewModel.updateSearchQuery(searchQuery, id)
                                    devotionalViewModel.loadDailyVerse(id, preferences.languagePreference)
                                },
                                onOpenVerse = { bookName, chapter, verse ->
                                    openPassageInReader(bookName, chapter, verse)
                                },
                                onBack = {
                                    navigateToTab(AppRoutes.DASHBOARD)
                                }
                            )

                            3 -> BookmarksLibraryScreen(
                                bookmarks = bookmarks,
                                highlights = highlights,
                                notes = notes,
                                defaultBookName = selectedBook.name,
                                defaultChapter = selectedChapter,
                                onOpenPassage = { bookName, chapter, verse ->
                                    openPassageInReader(bookName, chapter, verse)
                                },
                                onRemoveBookmark = { id -> bibleViewModel.removeBookmark(id) },
                                onRemoveHighlight = { id -> bibleViewModel.removeHighlight(id) },
                                onSaveNote = { id, bookName, chapter, verse, title, content ->
                                    bibleViewModel.savePersonalNote(
                                        id = id,
                                        bookName = bookName,
                                        chapter = chapter,
                                        verse = verse,
                                        title = title,
                                        content = content,
                                        translationId = preferences.selectedTranslationId
                                    )
                                },
                                onDeleteNote = { id -> bibleViewModel.deletePersonalNote(id) }
                            )

                            4 -> SettingsScreen(
                                preferences = preferences,
                                onBack = { navigateToTab(AppRoutes.DASHBOARD) },
                                onReaderThemeVariantChange = { variant ->
                                    mainViewModel.setReaderThemeVariant(variant)
                                },
                                onNotificationsChange = { mainViewModel.setNotificationsEnabled(it) },
                                onDailyVerseTimeChange = { hour, minute ->
                                    mainViewModel.setDailyVerseTime(hour, minute)
                                },
                                onOpenProfile = {
                                    showProfileSheet = true
                                },
                                onOpenAdminPanel = {
                                    showAdminPasswordDialog = true
                                }
                            )
                        }
                    }
                }
            }

            // Floating 5-Tab Translucent Paper Bottom Navigation Bar (1:1 Screenshot Match)
            AnimatedVisibility(
                visible = !showDailyGospel && !showAssistant && !showAdminPanel,
                enter = fadeIn(tween(200)) + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut(tween(160)) + slideOutVertically(targetOffsetY = { it / 2 }),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                FloatingPaperBottomBar(
                    tabs = tabs,
                    pagerState = pagerState,
                    onSelectTab = { route ->
                        navigateToTab(route)
                    }
                )
            }

            // Full-screen overlay for Daily Gospel & Devotional Study
            AnimatedVisibility(
                visible = showDailyGospel,
                enter = if (reducedMotion) fadeIn(tween(120)) else (
                    slideInHorizontally(
                        initialOffsetX = { it / 3 },
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn(tween(240))
                ),
                exit = if (reducedMotion) fadeOut(tween(120)) else (
                    slideOutHorizontally(
                        targetOffsetX = { it / 3 },
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    ) + fadeOut(tween(180))
                )
            ) {
                BackHandler(enabled = showDailyGospel) {
                    showDailyGospel = false
                }
                PaperBackground {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .navigationBarsPadding()
                    ) {
                        ModalEditorialTopBar(
                            title = "Daily Gospel & Study",
                            onBack = { showDailyGospel = false }
                        )
                        DailyGospelScreen(
                            gospelState = gospelState,
                            fontSizeSp = preferences.fontSizeSp,
                            shouldMinimizeData = connectivitySnapshot.shouldMinimizeData,
                            onNextGospelReading = {
                                devotionalViewModel.selectNextGospelReading(
                                    translationId = preferences.selectedTranslationId,
                                    language = preferences.languagePreference
                                )
                            },
                            onResetTodaysGospel = {
                                devotionalViewModel.resetToTodaysGospel(
                                    translationId = preferences.selectedTranslationId,
                                    language = preferences.languagePreference
                                )
                            },
                            onRetry = {
                                devotionalViewModel.loadDailyGospel(
                                    translationId = preferences.selectedTranslationId,
                                    language = preferences.languagePreference,
                                    forceRefreshAi = true
                                )
                            },
                            onReadFullChapter = { bookName, chapter ->
                                showDailyGospel = false
                                openPassageInReader(bookName, chapter, 1)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Full-screen overlay for AI Bible Assistant
            AnimatedVisibility(
                visible = showAssistant,
                enter = if (reducedMotion) fadeIn(tween(120)) else (
                    slideInHorizontally(
                        initialOffsetX = { it / 3 },
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn(tween(240))
                ),
                exit = if (reducedMotion) fadeOut(tween(120)) else (
                    slideOutHorizontally(
                        targetOffsetX = { it / 3 },
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    ) + fadeOut(tween(180))
                )
            ) {
                BackHandler(enabled = showAssistant) {
                    showAssistant = false
                }
                PaperBackground {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .navigationBarsPadding()
                    ) {
                        ModalEditorialTopBar(
                            title = "Bible Study Assistant",
                            onBack = { showAssistant = false }
                        )
                        BibleAssistantScreen(
                            messages = chatMessages,
                            isGenerating = isGeneratingChat,
                            suggestedPrompts = assistantViewModel.suggestedPrompts,
                            connectivitySnapshot = connectivitySnapshot,
                            savedAnswers = savedAnswers,
                            onSendMessage = { question ->
                                assistantViewModel.sendMessage(
                                    question = question,
                                    language = preferences.languagePreference
                                )
                            },
                            onSaveAnswer = { msgId -> assistantViewModel.saveAssistantMessage(msgId) },
                            onOpenSavedAnswers = {
                                offlineHubSection = OfflineHubSection.SAVED_AI
                                showOfflineHub = true
                            },
                            onClearChat = { assistantViewModel.clearConversation() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Password-Protected Admin Panel Overlay
            AnimatedVisibility(
                visible = showAdminPanel,
                enter = if (reducedMotion) fadeIn(tween(120)) else (
                    slideInHorizontally(
                        initialOffsetX = { it / 3 },
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn(tween(240))
                ),
                exit = if (reducedMotion) fadeOut(tween(120)) else (
                    slideOutHorizontally(
                        targetOffsetX = { it / 3 },
                        animationSpec = tween(200, easing = FastOutSlowInEasing)
                    ) + fadeOut(tween(180))
                )
            ) {
                AdminPanelSheet(
                    preferences = preferences,
                    connectivitySnapshot = connectivitySnapshot,
                    cachedChapterCount = cachedChapterCount,
                    pendingSyncCount = pendingSyncCount,
                    onLockAndClose = { showAdminPanel = false },
                    onPublishDailyVerse = { ref, book, ch, v, text ->
                        mainViewModel.setAdminDailyVerse(ref, book, ch, v, text)
                    },
                    onResetDailyVerse = {
                        mainViewModel.clearAdminDailyVerse()
                    },
                    onUpdateDeveloperProfile = { name, role, ig, tt, fb ->
                        mainViewModel.updateDeveloperProfile(name, role, ig, tt, fb)
                    },
                    onUpdateDeveloperPhoto = { uri ->
                        mainViewModel.updateDeveloperPhoto(uri)
                    },
                    onRemoveDeveloperPhoto = {
                        mainViewModel.removeDeveloperPhoto()
                    },
                    onFontSizeChange = { mainViewModel.setFontSizeSp(it) },
                    onTranslationChange = { id ->
                        mainViewModel.setTranslation(id)
                        devotionalViewModel.loadDailyVerse(id, preferences.languagePreference)
                        devotionalViewModel.loadDailyGospel(id, preferences.languagePreference)
                    },
                    onLanguageChange = { lang ->
                        mainViewModel.setLanguage(lang)
                        devotionalViewModel.loadDailyVerse(preferences.selectedTranslationId, lang)
                        devotionalViewModel.loadDailyGospel(preferences.selectedTranslationId, lang)
                    },
                    onLowDataSettingChange = { mainViewModel.setLowDataSetting(it) },
                    onWifiOnlyDownloadsChange = { mainViewModel.setWifiOnlyDownloads(it) },
                    onAutoSyncChange = { mainViewModel.setAutoSyncEnabled(it) },
                    onOpenOfflineHub = {
                        offlineHubSection = OfflineHubSection.CONNECTIVITY
                        showOfflineHub = true
                    },
                    onClearAllData = {
                        showAdminPanel = false
                        mainViewModel.clearAllLocalData()
                    }
                )
            }

            if (showAdminPasswordDialog) {
                AdminPasswordDialog(
                    onVerifyPassword = { mainViewModel.verifyAdminPassword(it) },
                    onUnlocked = {
                        showAdminPasswordDialog = false
                        showAdminPanel = true
                    },
                    onDismiss = { showAdminPasswordDialog = false }
                )
            }

            // Profile Glass Sheet
            if (showProfileSheet) {
                ProfileGlassSheet(
                    preferences = preferences,
                    bookmarkCount = bookmarks.size,
                    historyCount = history.size,
                    onDismiss = { showProfileSheet = false },
                    onUpdatePhotoUri = { uri -> mainViewModel.updateProfilePhoto(uri) },
                    onRemovePhoto = { mainViewModel.removeProfilePhoto() },
                    onOpenSettings = {
                        showProfileSheet = false
                        navigateToTab(AppRoutes.SETTINGS)
                    }
                )
            }

            // Hybrid Connectivity, Bible Packs, Saved AI & Offline Prayers Hub
            if (showOfflineHub) {
                OfflineHubSheet(
                    snapshot = connectivitySnapshot,
                    preferences = preferences,
                    downloadState = downloadState,
                    cachedChapterCount = cachedChapterCount,
                    pendingSyncCount = pendingSyncCount,
                    savedAiAnswers = savedAnswers,
                    initialSection = offlineHubSection,
                    onDismiss = { showOfflineHub = false },
                    onSetLowDataSetting = { mainViewModel.setLowDataSetting(it) },
                    onSetWifiOnlyDownloads = { mainViewModel.setWifiOnlyDownloads(it) },
                    onSetAutoSyncEnabled = { mainViewModel.setAutoSyncEnabled(it) },
                    onSyncNow = { mainViewModel.triggerManualSync() },
                    onDownloadPack = { pack, override -> mainViewModel.startPackDownload(pack, override) },
                    onCancelDownload = { mainViewModel.cancelDownload() },
                    onDeleteSavedAiAnswer = { id -> assistantViewModel.deleteSavedAnswer(id) }
                )
            }
        }
    }
}

@Composable
private fun ModalEditorialTopBar(
    title: String,
    onBack: () -> Unit
) {
    val paper = LocalPaperPalette.current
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
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = paper.primaryText
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = paper.primaryText
            )
        }
        HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)
    }
}

@Composable
private fun FloatingPaperBottomBar(
    tabs: List<NavTab>,
    pagerState: PagerState,
    onSelectTab: (String) -> Unit
) {
    val paper = LocalPaperPalette.current
    val reducedMotion = LocalReducedMotion.current
    val barShape = RoundedCornerShape(34.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = barShape,
                    ambientColor = Color.Black.copy(alpha = if (paper.isDark) 0.48f else 0.14f),
                    spotColor = Color.Black.copy(alpha = if (paper.isDark) 0.56f else 0.16f)
                )
                .clip(barShape)
                .background(
                    paper.surface.copy(alpha = if (paper.isDark) 0.92f else 0.88f)
                )
                .border(
                    width = 1.dp,
                    color = paper.border.copy(alpha = if (paper.isDark) 0.55f else 0.42f),
                    shape = barShape
                )
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val continuousPage = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                .coerceIn(0f, (tabs.size - 1).toFloat())

            // Gesture-tracked rounded pill backdrop (#DADBD4) behind active icon
            Box(
                modifier = Modifier
                    .offset {
                        val xPx = (tabWidth * continuousPage).toPx()
                        IntOffset(xPx.roundToInt(), 0)
                    }
                    .width(tabWidth)
                    .height(58.dp)
                    .padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 66.dp, height = 56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(paper.activeNav)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tab ->
                    val selected = pagerState.currentPage == index
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()

                    val iconScale by animateFloatAsState(
                        targetValue = when {
                            reducedMotion -> 1f
                            isPressed -> 0.88f
                            selected -> 1.04f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "tab_icon_scale"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) paper.primaryText else paper.primaryText.copy(alpha = 0.72f),
                        animationSpec = tween(180),
                        label = "tab_icon_tint"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 58.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = paper.darkAccent),
                                onClick = { onSelectTab(tab.route) }
                            )
                            .testTag(tab.testTag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = iconTint,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(4.5.dp)
                                    .clip(CircleShape)
                                    .background(paper.primaryText)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(4.5.dp))
                        }
                    }
                }
            }
        }
    }
}
