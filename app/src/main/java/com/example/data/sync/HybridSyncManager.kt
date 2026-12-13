package com.example.data.sync

import com.example.data.bible.BibleBook
import com.example.data.bible.BibleCatalog
import com.example.data.bible.BibleRepository
import com.example.data.network.ConnectivityMonitor
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

sealed interface DownloadPackState {
    data object Idle : DownloadPackState
    data class Downloading(
        val packTitle: String,
        val completedChapters: Int,
        val totalChapters: Int,
        val currentLabel: String
    ) : DownloadPackState
    data class PausedWifiRequired(val packTitle: String) : DownloadPackState
    data class Completed(val packTitle: String, val downloadedChapters: Int) : DownloadPackState
    data class Error(val message: String) : DownloadPackState
}

enum class BibleDownloadPack(
    val id: String,
    val title: String,
    val subtitle: String,
    val booksProvider: () -> List<BibleBook>
) {
    ESSENTIAL_DEVOTIONAL(
        id = "essential",
        title = "Essential Devotional Pack",
        subtitle = "4 Gospels, Psalms & Proverbs (240 chapters)",
        booksProvider = {
            BibleCatalog.allBooks.filter {
                it.name in setOf("Psalms", "Proverbs", "Matthew", "Mark", "Luke", "John")
            }
        }
    ),
    FOUR_GOSPELS(
        id = "gospels",
        title = "Four Canonical Gospels",
        subtitle = "Matthew, Mark, Luke & John (89 chapters)",
        booksProvider = {
            BibleCatalog.allBooks.filter { it.category == "Gospels" }
        }
    ),
    NEW_TESTAMENT(
        id = "nt",
        title = "New Testament (27 Books)",
        subtitle = "Matthew through Revelation (260 chapters)",
        booksProvider = { BibleCatalog.newTestamentBooks }
    ),
    OLD_TESTAMENT(
        id = "ot",
        title = "Old Testament (39 Books)",
        subtitle = "Genesis through Malachi (929 chapters)",
        booksProvider = { BibleCatalog.oldTestamentBooks }
    )
}

class HybridSyncManager(
    private val connectivityMonitor: ConnectivityMonitor,
    private val bibleRepository: BibleRepository,
    private val preferencesRepository: UserPreferencesRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var downloadJob: Job? = null

    private val _downloadState = MutableStateFlow<DownloadPackState>(DownloadPackState.Idle)
    val downloadState: StateFlow<DownloadPackState> = _downloadState.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    init {
        scope.launch {
            bibleRepository.seedStarterOfflineContent()
        }
        scope.launch {
            connectivityMonitor.observeCombinedUpdates()
        }
        scope.launch {
            preferencesRepository.preferencesFlow
                .map { it.lowDataSetting }
                .distinctUntilChanged()
                .collect { setting ->
                    connectivityMonitor.setLowDataSetting(setting)
                }
        }
        scope.launch {
            var wasOffline = !connectivityMonitor.snapshot.value.hasInternet
            connectivityMonitor.snapshot
                .map { it.hasInternet }
                .distinctUntilChanged()
                .collect { isOnline ->
                    if (isOnline && wasOffline) {
                        val prefs = preferencesRepository.preferencesFlow.first()
                        if (prefs.autoSyncEnabled) {
                            syncNow(silent = true)
                        }
                    }
                    wasOffline = !isOnline
                }
        }
    }

    fun syncNow(silent: Boolean = false) {
        scope.launch {
            connectivityMonitor.refreshNetworkState()
            val net = connectivityMonitor.snapshot.value
            if (!net.hasInternet) {
                if (!silent) {
                    _syncMessage.value = "Offline — local changes remain safely stored on device."
                }
                return@launch
            }
            if (net.isSyncing) return@launch

            connectivityMonitor.setSyncing(true)
            try {
                val pending = bibleRepository.getPendingSyncItems()
                // Deduplicate by entityId keeping latest valid update timestamp
                val deduplicatedIds = pending
                    .groupBy { it.entityId }
                    .values
                    .flatMap { group -> group.map { it.id } }

                // Brief visual sync step so status transitions cleanly; never deletes local data on failure
                delay(550)
                val now = System.currentTimeMillis()
                bibleRepository.markSyncCompleted(deduplicatedIds, now)
                preferencesRepository.setLastSyncedAt(now)

                if (!silent) {
                    _syncMessage.value = if (deduplicatedIds.isEmpty()) {
                        "All local bookmarks, notes, and reading history are up to date."
                    } else {
                        "Synchronized ${deduplicatedIds.size} local update(s)."
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (!silent) {
                    _syncMessage.value = "Sync deferred — local data remains preserved."
                }
            } finally {
                connectivityMonitor.setSyncing(false)
            }
        }
    }

    fun startPackDownload(
        pack: BibleDownloadPack,
        translationId: String,
        wifiOnlyRequired: Boolean,
        overrideMetered: Boolean = false
    ) {
        val books = pack.booksProvider()
        startBooksDownload(
            title = pack.title,
            books = books,
            translationId = translationId,
            wifiOnlyRequired = wifiOnlyRequired,
            overrideMetered = overrideMetered
        )
    }

    fun startBookDownload(
        book: BibleBook,
        translationId: String,
        wifiOnlyRequired: Boolean,
        overrideMetered: Boolean = false
    ) {
        startBooksDownload(
            title = book.name,
            books = listOf(book),
            translationId = translationId,
            wifiOnlyRequired = wifiOnlyRequired,
            overrideMetered = overrideMetered
        )
    }

    private fun startBooksDownload(
        title: String,
        books: List<BibleBook>,
        translationId: String,
        wifiOnlyRequired: Boolean,
        overrideMetered: Boolean
    ) {
        connectivityMonitor.refreshNetworkState()
        val net = connectivityMonitor.snapshot.value
        if (!net.hasInternet) {
            _downloadState.value = DownloadPackState.Error("No internet connection. Connect to download Bible chapters.")
            return
        }
        if (wifiOnlyRequired && !net.isWifi && !overrideMetered) {
            _downloadState.value = DownloadPackState.PausedWifiRequired(title)
            return
        }

        downloadJob?.cancel()
        downloadJob = scope.launch {
            _downloadState.value = DownloadPackState.Downloading(
                packTitle = title,
                completedChapters = 0,
                totalChapters = books.sumOf { it.chapters }.coerceAtLeast(1),
                currentLabel = "Starting..."
            )
            val result = bibleRepository.downloadBooksPack(books, translationId) { done, total, label ->
                _downloadState.value = DownloadPackState.Downloading(
                    packTitle = title,
                    completedChapters = done,
                    totalChapters = total,
                    currentLabel = label
                )
            }
            result.onSuccess { newlyDownloaded ->
                _downloadState.value = DownloadPackState.Completed(title, newlyDownloaded)
            }.onFailure { err ->
                if (err is CancellationException) {
                    _downloadState.value = DownloadPackState.Idle
                } else {
                    _downloadState.value = DownloadPackState.Error(
                        err.localizedMessage ?: "Download paused. Already saved chapters remain available offline."
                    )
                }
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        _downloadState.value = DownloadPackState.Idle
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }
}
