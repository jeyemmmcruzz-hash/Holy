package com.example.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.bible.BibleBook
import com.example.data.bible.BibleRepository
import com.example.data.network.ConnectivityMonitor
import com.example.data.network.ConnectivitySnapshot
import com.example.data.preferences.LowDataSetting
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.sync.BibleDownloadPack
import com.example.data.sync.DownloadPackState
import com.example.data.sync.HybridSyncManager
import com.example.ui.theme.ReaderThemeVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.security.MessageDigest

sealed interface AppEntryState {
    data object Loading : AppEntryState
    data class NeedsName(val prefs: UserPreferences) : AppEntryState
    data class Authenticated(val prefs: UserPreferences) : AppEntryState
}

private const val ADMIN_PASSWORD_SHA256 =
    "15e2b0d3c33891ebb0f1ef609ec419420c20e320ce94c65fbc8c3312448eb225"

class MainViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val bibleRepository: BibleRepository,
    private val connectivityMonitor: ConnectivityMonitor,
    private val syncManager: HybridSyncManager
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val entryState: StateFlow<AppEntryState> = preferencesRepository.preferencesFlow
        .map { prefs ->
            if (prefs.userName.isBlank()) {
                AppEntryState.NeedsName(prefs)
            } else {
                AppEntryState.Authenticated(prefs)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppEntryState.Loading
        )

    val connectivitySnapshot: StateFlow<ConnectivitySnapshot> = connectivityMonitor.snapshot

    val downloadState: StateFlow<DownloadPackState> = syncManager.downloadState

    val cachedChapterCount: StateFlow<Int> = bibleRepository.cachedChapterCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingSyncCount: StateFlow<Int> = bibleRepository.pendingSyncCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            syncManager.syncMessage.collect { msg ->
                if (!msg.isNullOrBlank()) {
                    _statusMessage.value = msg
                    syncManager.clearSyncMessage()
                }
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun submitName(name: String) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return
        viewModelScope.launch {
            val saved = preferencesRepository.setUserName(cleaned)
            if (saved) {
                _statusMessage.value = "Account name saved permanently."
            }
        }
    }

    fun verifyAdminPassword(password: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(password.trim().toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return digest == ADMIN_PASSWORD_SHA256
    }

    fun updateProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            val saved = preferencesRepository.saveProfilePhotoFromUri(uri)
            _statusMessage.value = if (saved != null) {
                "Profile photo updated."
            } else {
                "Could not save selected photo."
            }
        }
    }

    fun removeProfilePhoto() {
        viewModelScope.launch {
            preferencesRepository.removeProfilePhoto()
            _statusMessage.value = "Profile photo removed."
        }
    }

    fun updateDeveloperPhoto(uri: Uri) {
        viewModelScope.launch {
            val saved = preferencesRepository.saveDeveloperPhotoFromUri(uri)
            _statusMessage.value = if (saved != null) {
                "Developer profile photo updated."
            } else {
                "Could not save developer photo."
            }
        }
    }

    fun removeDeveloperPhoto() {
        viewModelScope.launch {
            preferencesRepository.removeDeveloperPhoto()
            _statusMessage.value = "Developer profile photo reset."
        }
    }

    fun updateDeveloperProfile(
        name: String,
        role: String,
        instagramUrl: String,
        tiktokUrl: String,
        facebookUrl: String
    ) {
        viewModelScope.launch {
            preferencesRepository.updateDeveloperProfile(
                name = name,
                role = role,
                instagramUrl = instagramUrl,
                tiktokUrl = tiktokUrl,
                facebookUrl = facebookUrl
            )
            _statusMessage.value = "Developer profile updated."
        }
    }

    fun setAdminDailyVerse(
        reference: String,
        bookName: String,
        chapter: Int,
        verseNumber: Int,
        text: String
    ) {
        if (reference.isBlank() || text.isBlank()) {
            _statusMessage.value = "Verse reference and text are required."
            return
        }
        viewModelScope.launch {
            preferencesRepository.setAdminDailyVerse(
                reference = reference,
                bookName = bookName,
                chapter = chapter,
                verseNumber = verseNumber,
                text = text
            )
            _statusMessage.value = "Daily Bible Verse published by Admin."
        }
    }

    fun clearAdminDailyVerse() {
        viewModelScope.launch {
            preferencesRepository.clearAdminDailyVerse()
            _statusMessage.value = "Daily Bible Verse reset to automatic rotation."
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setReaderThemeVariant(variant: ReaderThemeVariant) {
        viewModelScope.launch {
            preferencesRepository.setReaderThemeVariant(variant)
        }
    }

    fun setFontSizeSp(sizeSp: Float) {
        viewModelScope.launch {
            preferencesRepository.setFontSizeSp(sizeSp)
        }
    }

    fun setTranslation(translationId: String) {
        viewModelScope.launch {
            preferencesRepository.setSelectedTranslationId(translationId)
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            preferencesRepository.setLanguagePreference(language)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNotificationsEnabled(enabled)
        }
    }

    fun setDailyVerseTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesRepository.setDailyVerseTime(hour, minute)
        }
    }

    fun setLastReadPosition(bookName: String, chapter: Int, verse: Int = 1) {
        viewModelScope.launch {
            preferencesRepository.setLastReadPosition(bookName, chapter, verse)
        }
    }

    fun setLowDataSetting(setting: LowDataSetting) {
        viewModelScope.launch {
            preferencesRepository.setLowDataSetting(setting)
            connectivityMonitor.setLowDataSetting(setting)
        }
    }

    fun setWifiOnlyDownloads(wifiOnly: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setWifiOnlyDownloads(wifiOnly)
        }
    }

    fun setAutoSyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoSyncEnabled(enabled)
        }
    }

    fun triggerManualSync() {
        syncManager.syncNow(silent = false)
    }

    fun startPackDownload(pack: BibleDownloadPack, overrideMetered: Boolean = false) {
        val prefs = preferences.value
        syncManager.startPackDownload(
            pack = pack,
            translationId = prefs.selectedTranslationId,
            wifiOnlyRequired = prefs.wifiOnlyDownloads,
            overrideMetered = overrideMetered
        )
    }

    fun startBookDownload(book: BibleBook, overrideMetered: Boolean = false) {
        val prefs = preferences.value
        syncManager.startBookDownload(
            book = book,
            translationId = prefs.selectedTranslationId,
            wifiOnlyRequired = prefs.wifiOnlyDownloads,
            overrideMetered = overrideMetered
        )
    }

    fun cancelDownload() {
        syncManager.cancelDownload()
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            bibleRepository.clearAllLocalBibleData()
            preferencesRepository.clearAllLocalData()
            bibleRepository.seedStarterOfflineContent()
            _statusMessage.value = "All locally saved user data cleared."
        }
    }

    class Factory(
        private val preferencesRepository: UserPreferencesRepository,
        private val bibleRepository: BibleRepository,
        private val connectivityMonitor: ConnectivityMonitor,
        private val syncManager: HybridSyncManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                preferencesRepository,
                bibleRepository,
                connectivityMonitor,
                syncManager
            ) as T
        }
    }
}
