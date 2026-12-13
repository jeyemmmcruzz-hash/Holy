package com.example.data.preferences

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ReaderThemeVariant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "holy_word_prefs")

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class LowDataSetting(val label: String) {
    AUTO("Auto"),
    ALWAYS_ON("Always On"),
    OFF("Off")
}

data class UserPreferences(
    val userName: String = "",
    val isNameLocked: Boolean = false,
    val profilePhotoPath: String = "",
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val readerThemeVariant: ReaderThemeVariant = ReaderThemeVariant.PAPER,
    val fontSizeSp: Float = 18f,
    val selectedTranslationId: String = "kjv",
    val languagePreference: String = "English",
    val notificationsEnabled: Boolean = true,
    val dailyVerseHour: Int = 7,
    val dailyVerseMinute: Int = 0,
    val lastReadBook: String = "2 Chronicles",
    val lastReadChapter: Int = 24,
    val lastReadVerse: Int = 4,
    val lowDataSetting: LowDataSetting = LowDataSetting.AUTO,
    val wifiOnlyDownloads: Boolean = true,
    val autoSyncEnabled: Boolean = true,
    val lastSyncedAt: Long = 0L,
    // Admin-pinned Daily Bible Verse
    val adminDailyVerseRef: String = "",
    val adminDailyVerseBook: String = "",
    val adminDailyVerseChapter: Int = 0,
    val adminDailyVerseNumber: Int = 0,
    val adminDailyVerseText: String = "",
    // Admin-customizable Developer Profile
    val developerName: String = "JM Cruz",
    val developerRole: String = "Developer • Creator of HOLY WORD",
    val developerPhotoPath: String = "",
    val developerInstagramUrl: String = "https://www.instagram.com/jeye.mcruz23?hvrq=MXVsYXRrcmFsa2tocQ==",
    val developerTiktokUrl: String = "https://www.tiktok.com/@z3nosh1n?_r=1&_t=ZS-9CBLC98YjId",
    val developerFacebookUrl: String = "https://www.facebook.com/asteroid1542"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val IS_NAME_LOCKED = booleanPreferencesKey("is_name_locked")
        val PROFILE_PHOTO_PATH = stringPreferencesKey("profile_photo_path")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val READER_THEME_VARIANT = stringPreferencesKey("reader_theme_variant")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val TRANSLATION_ID = stringPreferencesKey("translation_id")
        val LANGUAGE = stringPreferencesKey("language")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DAILY_VERSE_HOUR = intPreferencesKey("daily_verse_hour")
        val DAILY_VERSE_MINUTE = intPreferencesKey("daily_verse_minute")
        val LAST_READ_BOOK = stringPreferencesKey("last_read_book")
        val LAST_READ_CHAPTER = intPreferencesKey("last_read_chapter")
        val LAST_READ_VERSE = intPreferencesKey("last_read_verse")
        val LOW_DATA_SETTING = stringPreferencesKey("low_data_setting")
        val WIFI_ONLY_DOWNLOADS = booleanPreferencesKey("wifi_only_downloads")
        val AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at")

        val ADMIN_VERSE_REF = stringPreferencesKey("admin_daily_verse_ref")
        val ADMIN_VERSE_BOOK = stringPreferencesKey("admin_daily_verse_book")
        val ADMIN_VERSE_CHAPTER = intPreferencesKey("admin_daily_verse_chapter")
        val ADMIN_VERSE_NUMBER = intPreferencesKey("admin_daily_verse_number")
        val ADMIN_VERSE_TEXT = stringPreferencesKey("admin_daily_verse_text")

        val DEV_NAME = stringPreferencesKey("developer_name")
        val DEV_ROLE = stringPreferencesKey("developer_role")
        val DEV_PHOTO_PATH = stringPreferencesKey("developer_photo_path")
        val DEV_INSTAGRAM_URL = stringPreferencesKey("developer_instagram_url")
        val DEV_TIKTOK_URL = stringPreferencesKey("developer_tiktok_url")
        val DEV_FACEBOOK_URL = stringPreferencesKey("developer_facebook_url")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.LIGHT.name
        val theme = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.LIGHT)
        val variantStr = prefs[Keys.READER_THEME_VARIANT] ?: ReaderThemeVariant.PAPER.name
        val variant = runCatching { ReaderThemeVariant.valueOf(variantStr) }.getOrDefault(ReaderThemeVariant.PAPER)
        val lowDataStr = prefs[Keys.LOW_DATA_SETTING] ?: LowDataSetting.AUTO.name
        val lowData = runCatching { LowDataSetting.valueOf(lowDataStr) }.getOrDefault(LowDataSetting.AUTO)
        val savedName = prefs[Keys.USER_NAME] ?: ""
        UserPreferences(
            userName = savedName,
            isNameLocked = prefs[Keys.IS_NAME_LOCKED] ?: savedName.isNotBlank(),
            profilePhotoPath = prefs[Keys.PROFILE_PHOTO_PATH] ?: "",
            themeMode = theme,
            readerThemeVariant = variant,
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 18f,
            selectedTranslationId = prefs[Keys.TRANSLATION_ID] ?: "kjv",
            languagePreference = prefs[Keys.LANGUAGE] ?: "English",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            dailyVerseHour = prefs[Keys.DAILY_VERSE_HOUR] ?: 7,
            dailyVerseMinute = prefs[Keys.DAILY_VERSE_MINUTE] ?: 0,
            lastReadBook = prefs[Keys.LAST_READ_BOOK] ?: "2 Chronicles",
            lastReadChapter = prefs[Keys.LAST_READ_CHAPTER] ?: 24,
            lastReadVerse = prefs[Keys.LAST_READ_VERSE] ?: 4,
            lowDataSetting = lowData,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY_DOWNLOADS] ?: true,
            autoSyncEnabled = prefs[Keys.AUTO_SYNC_ENABLED] ?: true,
            lastSyncedAt = prefs[Keys.LAST_SYNCED_AT] ?: 0L,
            adminDailyVerseRef = prefs[Keys.ADMIN_VERSE_REF] ?: "",
            adminDailyVerseBook = prefs[Keys.ADMIN_VERSE_BOOK] ?: "",
            adminDailyVerseChapter = prefs[Keys.ADMIN_VERSE_CHAPTER] ?: 0,
            adminDailyVerseNumber = prefs[Keys.ADMIN_VERSE_NUMBER] ?: 0,
            adminDailyVerseText = prefs[Keys.ADMIN_VERSE_TEXT] ?: "",
            developerName = prefs[Keys.DEV_NAME]?.takeIf { it.isNotBlank() } ?: "JM Cruz",
            developerRole = prefs[Keys.DEV_ROLE]?.takeIf { it.isNotBlank() } ?: "Developer • Creator of HOLY WORD",
            developerPhotoPath = prefs[Keys.DEV_PHOTO_PATH] ?: "",
            developerInstagramUrl = prefs[Keys.DEV_INSTAGRAM_URL]?.takeIf { it.isNotBlank() }
                ?: "https://www.instagram.com/jeye.mcruz23?hvrq=MXVsYXRrcmFsa2tocQ==",
            developerTiktokUrl = prefs[Keys.DEV_TIKTOK_URL]?.takeIf { it.isNotBlank() }
                ?: "https://www.tiktok.com/@z3nosh1n?_r=1&_t=ZS-9CBLC98YjId",
            developerFacebookUrl = prefs[Keys.DEV_FACEBOOK_URL]?.takeIf { it.isNotBlank() }
                ?: "https://www.facebook.com/asteroid1542"
        )
    }

    /**
     * Permanently saves the registered account display name on initial registration.
     * Once a non-blank name is locked, it cannot be overwritten by regular user profile edits.
     */
    suspend fun setUserName(name: String): Boolean {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return false
        var saved = false
        context.dataStore.edit { prefs ->
            val existing = prefs[Keys.USER_NAME].orEmpty()
            val locked = prefs[Keys.IS_NAME_LOCKED] ?: existing.isNotBlank()
            if (!locked || existing.isBlank()) {
                prefs[Keys.USER_NAME] = cleaned
                prefs[Keys.IS_NAME_LOCKED] = true
                saved = true
            }
        }
        return saved
    }

    suspend fun saveProfilePhotoFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val destFile = File(context.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
            context.filesDir.listFiles()?.filter {
                it.name.startsWith("profile_avatar_")
            }?.forEach { it.delete() }

            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            val savedPath = destFile.absolutePath
            context.dataStore.edit { prefs ->
                prefs[Keys.PROFILE_PHOTO_PATH] = savedPath
            }
            savedPath
        }.getOrNull()
    }

    suspend fun removeProfilePhoto() {
        withContext(Dispatchers.IO) {
            context.filesDir.listFiles()?.filter {
                it.name.startsWith("profile_avatar_")
            }?.forEach { it.delete() }
        }
        context.dataStore.edit { prefs ->
            prefs[Keys.PROFILE_PHOTO_PATH] = ""
        }
    }

    suspend fun saveDeveloperPhotoFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val destFile = File(context.filesDir, "dev_avatar_${System.currentTimeMillis()}.jpg")
            context.filesDir.listFiles()?.filter {
                it.name.startsWith("dev_avatar_")
            }?.forEach { it.delete() }

            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            val savedPath = destFile.absolutePath
            context.dataStore.edit { prefs ->
                prefs[Keys.DEV_PHOTO_PATH] = savedPath
            }
            savedPath
        }.getOrNull()
    }

    suspend fun removeDeveloperPhoto() {
        withContext(Dispatchers.IO) {
            context.filesDir.listFiles()?.filter {
                it.name.startsWith("dev_avatar_")
            }?.forEach { it.delete() }
        }
        context.dataStore.edit { prefs ->
            prefs[Keys.DEV_PHOTO_PATH] = ""
        }
    }

    suspend fun updateDeveloperProfile(
        name: String,
        role: String,
        instagramUrl: String,
        tiktokUrl: String,
        facebookUrl: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEV_NAME] = name.trim().ifBlank { "JM Cruz" }
            prefs[Keys.DEV_ROLE] = role.trim().ifBlank { "Developer • Creator of HOLY WORD" }
            prefs[Keys.DEV_INSTAGRAM_URL] = instagramUrl.trim()
            prefs[Keys.DEV_TIKTOK_URL] = tiktokUrl.trim()
            prefs[Keys.DEV_FACEBOOK_URL] = facebookUrl.trim()
        }
    }

    suspend fun setAdminDailyVerse(
        reference: String,
        bookName: String,
        chapter: Int,
        verseNumber: Int,
        text: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ADMIN_VERSE_REF] = reference.trim()
            prefs[Keys.ADMIN_VERSE_BOOK] = bookName.trim()
            prefs[Keys.ADMIN_VERSE_CHAPTER] = chapter.coerceAtLeast(1)
            prefs[Keys.ADMIN_VERSE_NUMBER] = verseNumber.coerceAtLeast(1)
            prefs[Keys.ADMIN_VERSE_TEXT] = text.trim()
        }
    }

    suspend fun clearAdminDailyVerse() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.ADMIN_VERSE_REF)
            prefs.remove(Keys.ADMIN_VERSE_BOOK)
            prefs.remove(Keys.ADMIN_VERSE_CHAPTER)
            prefs.remove(Keys.ADMIN_VERSE_NUMBER)
            prefs.remove(Keys.ADMIN_VERSE_TEXT)
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
            prefs[Keys.READER_THEME_VARIANT] = when (mode) {
                ThemeMode.DARK -> ReaderThemeVariant.VIGIL.name
                ThemeMode.LIGHT, ThemeMode.SYSTEM -> ReaderThemeVariant.PAPER.name
            }
        }
    }

    suspend fun setReaderThemeVariant(variant: ReaderThemeVariant) {
        context.dataStore.edit { prefs ->
            prefs[Keys.READER_THEME_VARIANT] = variant.name
            prefs[Keys.THEME_MODE] = if (variant == ReaderThemeVariant.VIGIL) {
                ThemeMode.DARK.name
            } else {
                ThemeMode.LIGHT.name
            }
        }
    }

    suspend fun setFontSizeSp(size: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE_SP] = size.coerceIn(14f, 26f)
        }
    }

    suspend fun setSelectedTranslationId(translationId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TRANSLATION_ID] = translationId
        }
    }

    suspend fun setLanguagePreference(language: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setDailyVerseTime(hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_VERSE_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.DAILY_VERSE_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setLastReadPosition(bookName: String, chapter: Int, verse: Int = 1) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_READ_BOOK] = bookName
            prefs[Keys.LAST_READ_CHAPTER] = chapter.coerceAtLeast(1)
            prefs[Keys.LAST_READ_VERSE] = verse.coerceAtLeast(1)
        }
    }

    suspend fun setLowDataSetting(setting: LowDataSetting) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOW_DATA_SETTING] = setting.name
        }
    }

    suspend fun setWifiOnlyDownloads(wifiOnly: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WIFI_ONLY_DOWNLOADS] = wifiOnly
        }
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTO_SYNC_ENABLED] = enabled
        }
    }

    suspend fun setLastSyncedAt(timestamp: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SYNCED_AT] = timestamp
        }
    }

    suspend fun clearAllLocalData() {
        withContext(Dispatchers.IO) {
            context.filesDir.listFiles()?.filter {
                it.name.startsWith("profile_avatar_") || it.name.startsWith("dev_avatar_")
            }?.forEach { it.delete() }
        }
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
