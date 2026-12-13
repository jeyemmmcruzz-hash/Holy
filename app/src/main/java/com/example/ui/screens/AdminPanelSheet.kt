package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.bible.BibleCatalog
import com.example.data.bible.BibleStudyData
import com.example.data.network.ConnectivitySnapshot
import com.example.data.offline.OfflineBibleKnowledge
import com.example.data.preferences.LowDataSetting
import com.example.data.preferences.UserPreferences
import com.example.notifications.DailyVerseNotificationHelper
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassTextField
import com.example.ui.components.PaperBackground
import com.example.ui.components.PaperCard
import com.example.ui.theme.LocalPaperPalette
import com.example.ui.theme.ScriptureFontFamily
import java.io.File
import kotlin.math.roundToInt

private val ADMIN_SUPPORTED_LANGUAGES = listOf(
    "English", "Tagalog", "Spanish", "French", "Portuguese", "Korean", "Chinese"
)

@Composable
fun AdminPasswordDialog(
    onVerifyPassword: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onDismiss: () -> Unit
) {
    val paper = LocalPaperPalette.current
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    fun submit() {
        if (onVerifyPassword(password)) {
            showError = false
            onUnlocked()
        } else {
            showError = true
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = paper.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = paper.primaryText, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Admin Access", color = paper.primaryText, fontWeight = FontWeight.SemiBold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter the admin password to manage Daily Bible Verse, Developer Profile, and restricted settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = paper.secondaryText
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        if (showError) showError = false
                    },
                    placeholder = { Text("Admin password", color = paper.secondaryText) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    isError = showError,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = paper.card,
                        unfocusedContainerColor = paper.card,
                        focusedBorderColor = paper.darkAccent,
                        unfocusedBorderColor = paper.border.copy(alpha = 0.5f),
                        focusedTextColor = paper.primaryText,
                        unfocusedTextColor = paper.primaryText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )
                if (showError) {
                    Text(
                        text = "Incorrect admin password.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { submit() },
                modifier = Modifier.testTag("admin_password_unlock_button")
            ) {
                Text("Unlock", color = paper.darkAccent, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = paper.secondaryText)
            }
        }
    )
}

@Composable
fun AdminPanelSheet(
    preferences: UserPreferences,
    connectivitySnapshot: ConnectivitySnapshot,
    cachedChapterCount: Int,
    pendingSyncCount: Int,
    onLockAndClose: () -> Unit,
    onPublishDailyVerse: (reference: String, bookName: String, chapter: Int, verseNumber: Int, text: String) -> Unit,
    onResetDailyVerse: () -> Unit,
    onUpdateDeveloperProfile: (name: String, role: String, ig: String, tt: String, fb: String) -> Unit,
    onUpdateDeveloperPhoto: (Uri) -> Unit,
    onRemoveDeveloperPhoto: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onTranslationChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onLowDataSettingChange: (LowDataSetting) -> Unit,
    onWifiOnlyDownloadsChange: (Boolean) -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onOpenOfflineHub: () -> Unit,
    onClearAllData: () -> Unit
) {
    val context = LocalContext.current
    val paper = LocalPaperPalette.current
    val activePayload = remember(preferences) { DailyVerseNotificationHelper.resolveActiveVerse(preferences) }

    var verseRefDraft by remember(preferences.adminDailyVerseRef) {
        mutableStateOf(preferences.adminDailyVerseRef.ifBlank { activePayload.reference })
    }
    var verseBookDraft by remember(preferences.adminDailyVerseBook) {
        mutableStateOf(preferences.adminDailyVerseBook.ifBlank { activePayload.bookName })
    }
    var verseChapterDraft by remember(preferences.adminDailyVerseChapter) {
        mutableStateOf((if (preferences.adminDailyVerseChapter > 0) preferences.adminDailyVerseChapter else activePayload.chapter).toString())
    }
    var verseNumDraft by remember(preferences.adminDailyVerseNumber) {
        mutableStateOf((if (preferences.adminDailyVerseNumber > 0) preferences.adminDailyVerseNumber else activePayload.verseNumber).toString())
    }
    var verseTextDraft by remember(preferences.adminDailyVerseText) {
        mutableStateOf(preferences.adminDailyVerseText.ifBlank { activePayload.text })
    }

    var devNameDraft by remember(preferences.developerName) { mutableStateOf(preferences.developerName) }
    var devRoleDraft by remember(preferences.developerRole) { mutableStateOf(preferences.developerRole) }
    var devIgDraft by remember(preferences.developerInstagramUrl) { mutableStateOf(preferences.developerInstagramUrl) }
    var devTtDraft by remember(preferences.developerTiktokUrl) { mutableStateOf(preferences.developerTiktokUrl) }
    var devFbDraft by remember(preferences.developerFacebookUrl) { mutableStateOf(preferences.developerFacebookUrl) }
    var showClearDialog by remember { mutableStateOf(false) }

    val devPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onUpdateDeveloperPhoto(uri) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            DailyVerseNotificationHelper.showDailyVerseNotification(context, preferences)
            Toast.makeText(context, "Daily Bible Verse notification sent", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(onBack = onLockAndClose)

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = paper.surface,
            title = { Text("Clear Locally Saved Data?", color = paper.primaryText) },
            text = {
                Text(
                    "This removes all saved user profiles, bookmarks, highlights, cached chapters, and preferences from this device.",
                    color = paper.secondaryText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                    }
                ) { Text("Clear Data", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel", color = paper.secondaryText) }
            }
        )
    }

    PaperBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(paper.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = paper.darkAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "ADMIN PANEL",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
                            color = paper.primaryText
                        )
                        Text(
                            text = "Restricted configuration & publishing",
                            style = MaterialTheme.typography.labelSmall,
                            color = paper.secondaryText
                        )
                    }
                }
                LiquidGlassChip(
                    label = "Lock & Close",
                    selected = true,
                    icon = Icons.Rounded.Lock,
                    onClick = onLockAndClose,
                    modifier = Modifier.testTag("admin_lock_close_button")
                )
            }
            HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. DAILY BIBLE VERSE ADMIN CONTROL
                    Text(
                        text = "DAILY BIBLE VERSE CONTROL",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.SemiBold),
                        color = paper.secondaryText
                    )
                    PaperCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val isPinned = preferences.adminDailyVerseRef.isNotBlank() && preferences.adminDailyVerseText.isNotBlank()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isPinned) "Status: Admin Pinned Verse" else "Status: Auto Daily Rotation",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = paper.primaryText
                                )
                                if (isPinned) {
                                    LiquidGlassChip(
                                        label = "Reset Auto",
                                        selected = false,
                                        icon = Icons.Rounded.Refresh,
                                        onClick = onResetDailyVerse
                                    )
                                }
                            }

                            Text(
                                text = "Quick Presets:",
                                style = MaterialTheme.typography.labelSmall,
                                color = paper.secondaryText
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BibleStudyData.randomDailyVerses.take(8).forEach { seed ->
                                    LiquidGlassChip(
                                        label = seed.reference,
                                        selected = verseRefDraft == seed.reference,
                                        onClick = {
                                            verseRefDraft = seed.reference
                                            verseBookDraft = seed.bookName
                                            verseChapterDraft = seed.chapter.toString()
                                            verseNumDraft = seed.verseStart.toString()
                                            val matched = OfflineBibleKnowledge.starterScriptureVerses.firstOrNull {
                                                it.bookName.equals(seed.bookName, ignoreCase = true) &&
                                                    it.chapter == seed.chapter &&
                                                    it.verse == seed.verseStart
                                            }
                                            if (matched != null) {
                                                verseTextDraft = matched.text
                                            }
                                        }
                                    )
                                }
                            }

                            LiquidGlassTextField(
                                value = verseRefDraft,
                                onValueChange = { verseRefDraft = it },
                                placeholder = "Reference (e.g. Jeremiah 29:11)",
                                leadingIcon = Icons.Rounded.MenuBook,
                                modifier = Modifier.testTag("admin_verse_ref_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiquidGlassTextField(
                                    value = verseBookDraft,
                                    onValueChange = { verseBookDraft = it },
                                    placeholder = "Book",
                                    modifier = Modifier.weight(1.4f)
                                )
                                LiquidGlassTextField(
                                    value = verseChapterDraft,
                                    onValueChange = { ch -> verseChapterDraft = ch.filter { it.isDigit() } },
                                    placeholder = "Ch",
                                    modifier = Modifier.weight(0.7f)
                                )
                                LiquidGlassTextField(
                                    value = verseNumDraft,
                                    onValueChange = { v -> verseNumDraft = v.filter { it.isDigit() } },
                                    placeholder = "V#",
                                    modifier = Modifier.weight(0.7f)
                                )
                            }
                            LiquidGlassTextField(
                                value = verseTextDraft,
                                onValueChange = { verseTextDraft = it },
                                placeholder = "Scripture text for Daily Verse",
                                singleLine = false,
                                modifier = Modifier.testTag("admin_verse_text_input")
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiquidGlassButton(
                                    text = "Publish Verse",
                                    onClick = {
                                        onPublishDailyVerse(
                                            verseRefDraft,
                                            verseBookDraft.ifBlank { "Psalms" },
                                            verseChapterDraft.toIntOrNull() ?: 1,
                                            verseNumDraft.toIntOrNull() ?: 1,
                                            verseTextDraft
                                        )
                                    },
                                    leadingIcon = Icons.Rounded.Check,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_publish_verse_button")
                                )
                                LiquidGlassButton(
                                    text = "Push Alert",
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            DailyVerseNotificationHelper.showDailyVerseNotification(context, preferences)
                                            Toast.makeText(context, "Daily Bible Verse notification sent", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                                    accentGradient = false,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 2. DEVELOPER PROFILE EDITOR (Admin-only)
                    Text(
                        text = "DEVELOPER PROFILE",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.SemiBold),
                        color = paper.secondaryText
                    )
                    PaperCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                val devFile = preferences.developerPhotoPath
                                    .takeIf { it.isNotBlank() }
                                    ?.let { File(it) }
                                    ?.takeIf { it.exists() }
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(paper.secondarySurface)
                                        .border(1.5.dp, paper.darkAccent, CircleShape)
                                        .clickable {
                                            devPhotoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (devFile != null) {
                                        AsyncImage(
                                            model = devFile,
                                            contentDescription = "Developer profile photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_dev_avatar_1797132480901),
                                            contentDescription = "Default developer photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    LiquidGlassChip(
                                        label = "Set Developer Photo",
                                        selected = true,
                                        icon = Icons.Rounded.PhotoCamera,
                                        onClick = {
                                            devPhotoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        modifier = Modifier.testTag("admin_dev_photo_button")
                                    )
                                    if (preferences.developerPhotoPath.isNotBlank()) {
                                        LiquidGlassChip(
                                            label = "Reset Photo",
                                            selected = false,
                                            onClick = onRemoveDeveloperPhoto
                                        )
                                    }
                                }
                            }

                            LiquidGlassTextField(
                                value = devNameDraft,
                                onValueChange = { devNameDraft = it },
                                placeholder = "Developer display name",
                                leadingIcon = Icons.Rounded.Person,
                                modifier = Modifier.testTag("admin_dev_name_input")
                            )
                            LiquidGlassTextField(
                                value = devRoleDraft,
                                onValueChange = { devRoleDraft = it },
                                placeholder = "Developer role / tagline"
                            )
                            LiquidGlassTextField(
                                value = devIgDraft,
                                onValueChange = { devIgDraft = it },
                                placeholder = "Instagram URL"
                            )
                            LiquidGlassTextField(
                                value = devTtDraft,
                                onValueChange = { devTtDraft = it },
                                placeholder = "TikTok URL"
                            )
                            LiquidGlassTextField(
                                value = devFbDraft,
                                onValueChange = { devFbDraft = it },
                                placeholder = "Facebook URL"
                            )
                            LiquidGlassButton(
                                text = "Save Developer Profile",
                                onClick = {
                                    onUpdateDeveloperProfile(devNameDraft, devRoleDraft, devIgDraft, devTtDraft, devFbDraft)
                                },
                                leadingIcon = Icons.Rounded.Check,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_save_dev_profile_button")
                            )
                        }
                    }

                    // 3. RESTRICTED SYSTEM SETTINGS (Admin-Only)
                    Text(
                        text = "ADMIN SYSTEM SETTINGS",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.6.sp, fontWeight = FontWeight.SemiBold),
                        color = paper.secondaryText
                    )
                    PaperCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = paper.primaryText, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Scripture Font Size", style = MaterialTheme.typography.titleSmall, color = paper.primaryText)
                                }
                                Text("${preferences.fontSizeSp.roundToInt()} sp", style = MaterialTheme.typography.labelLarge, color = paper.primaryText)
                            }
                            Slider(
                                value = preferences.fontSizeSp,
                                onValueChange = onFontSizeChange,
                                valueRange = 14f..26f,
                                steps = 5
                            )
                            Text(
                                text = "“Thy word is a lamp unto my feet, and a light unto my path.”",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = ScriptureFontFamily,
                                    fontSize = preferences.fontSizeSp.sp
                                ),
                                color = paper.secondaryText
                            )

                            HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Translate, contentDescription = null, tint = paper.primaryText, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Default Bible Translation", style = MaterialTheme.typography.titleSmall, color = paper.primaryText)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                BibleCatalog.translations.forEach { t ->
                                    val isSelected = preferences.selectedTranslationId == t.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) paper.activeNav else paper.card)
                                            .border(0.8.dp, if (isSelected) paper.darkAccent else paper.subtleBorder, RoundedCornerShape(12.dp))
                                            .clickable { onTranslationChange(t.id) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${t.shortName} — ${t.fullName}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium), color = paper.primaryText)
                                        if (isSelected) Icon(Icons.Rounded.Check, contentDescription = null, tint = paper.darkAccent, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = paper.primaryText, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("AI Study Language", style = MaterialTheme.typography.titleSmall, color = paper.primaryText)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ADMIN_SUPPORTED_LANGUAGES.forEach { lang ->
                                    LiquidGlassChip(
                                        label = lang,
                                        selected = preferences.languagePreference == lang,
                                        onClick = { onLanguageChange(lang) }
                                    )
                                }
                            }

                            HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.DataSaverOn, contentDescription = null, tint = paper.primaryText, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Offline & Sync (${connectivitySnapshot.transportLabel})", style = MaterialTheme.typography.titleSmall, color = paper.primaryText)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LowDataSetting.entries.forEach { setting ->
                                    LiquidGlassChip(
                                        label = setting.label,
                                        selected = preferences.lowDataSetting == setting,
                                        onClick = { onLowDataSettingChange(setting) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Wi-Fi Only Downloads", style = MaterialTheme.typography.bodyMedium, color = paper.primaryText)
                                Switch(checked = preferences.wifiOnlyDownloads, onCheckedChange = onWifiOnlyDownloadsChange)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Auto-Sync on Reconnect", style = MaterialTheme.typography.bodyMedium, color = paper.primaryText)
                                Switch(checked = preferences.autoSyncEnabled, onCheckedChange = onAutoSyncChange)
                            }
                            LiquidGlassButton(
                                text = "Open Offline Hub ($cachedChapterCount ch · $pendingSyncCount sync)",
                                onClick = onOpenOfflineHub,
                                leadingIcon = Icons.Rounded.CloudDownload,
                                accentGradient = false,
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showClearDialog = true }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Reset All Local App Data", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
