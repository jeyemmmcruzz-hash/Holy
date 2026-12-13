package com.example.ui.screens

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.bible.BibleCatalog
import com.example.data.preferences.UserPreferences
import com.example.notifications.DailyVerseNotificationHelper
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.PaperCard
import com.example.ui.theme.LocalPaperPalette
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.ReaderThemeVariant
import com.example.ui.theme.ScriptureFontFamily
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProfileGlassSheet(
    preferences: UserPreferences,
    bookmarkCount: Int,
    historyCount: Int,
    onDismiss: () -> Unit,
    onUpdatePhotoUri: (android.net.Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val paper = LocalPaperPalette.current
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val initialOffsetPx = with(density) { 460.dp.toPx() }
    val dismissThresholdPx = with(density) { 120.dp.toPx() }
    var sheetHeightPx by remember { mutableFloatStateOf(initialOffsetPx) }
    val offsetY = remember { Animatable(if (reducedMotion) 0f else initialOffsetPx) }

    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            offsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    fun dismissAnimated(afterDismiss: () -> Unit = onDismiss) {
        scope.launch {
            if (!reducedMotion) {
                offsetY.animateTo(
                    targetValue = sheetHeightPx.coerceAtLeast(initialOffsetPx),
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                )
            }
            afterDismiss()
        }
    }

    BackHandler { dismissAnimated() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdatePhotoUri(uri)
        }
    }

    val scrimProgress = (1f - (offsetY.value.coerceAtLeast(0f) / sheetHeightPx.coerceAtLeast(1f)))
        .coerceIn(0f, 1f)
    val sheetShape = RoundedCornerShape(30.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.34f * scrimProgress))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { dismissAnimated() }
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .onSizeChanged { size ->
                    if (size.height > 0) {
                        sheetHeightPx = size.height.toFloat()
                    }
                }
                .offset { IntOffset(0, offsetY.value.roundToInt()) }
                .draggable(
                    orientation = Orientation.Vertical,
                    state = rememberDraggableState { delta ->
                        scope.launch {
                            val current = offsetY.value
                            val next = if (current + delta < 0f) {
                                (current + delta * 0.18f).coerceAtLeast(-with(density) { 20.dp.toPx() })
                            } else {
                                current + delta
                            }
                            offsetY.snapTo(next)
                        }
                    },
                    onDragStopped = { velocity ->
                        if (offsetY.value > dismissThresholdPx || velocity > 950f) {
                            dismissAnimated()
                        } else {
                            scope.launch {
                                offsetY.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.85f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                    }
                )
                .shadow(elevation = 20.dp, shape = sheetShape)
                .clip(sheetShape)
                .background(paper.surface)
                .border(1.dp, paper.border.copy(alpha = 0.45f), sheetShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 22.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(paper.secondaryText.copy(alpha = 0.35f))
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "MY PROFILE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    ),
                    color = paper.secondaryText
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier.size(98.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val photoFile = preferences.profilePhotoPath
                        .takeIf { it.isNotBlank() }
                        ?.let { File(it) }
                        ?.takeIf { it.exists() }

                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(paper.secondarySurface)
                            .border(1.5.dp, paper.darkAccent, CircleShape)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("profile_avatar_picker"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoFile != null) {
                            AsyncImage(
                                model = photoFile,
                                contentDescription = "User profile picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Default profile icon",
                                tint = paper.primaryText,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(paper.darkAccent)
                            .border(2.dp, paper.surface, CircleShape)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = "Upload or change profile picture",
                            tint = paper.onDarkAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassChip(
                        label = if (preferences.profilePhotoPath.isBlank()) "Upload Photo" else "Change Photo",
                        selected = true,
                        icon = Icons.Rounded.PhotoCamera,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("upload_photo_button")
                    )
                    if (preferences.profilePhotoPath.isNotBlank()) {
                        LiquidGlassChip(
                            label = "Remove",
                            selected = false,
                            onClick = onRemovePhoto
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "REGISTERED ACCOUNT NAME",
                                style = MaterialTheme.typography.labelSmall,
                                color = paper.secondaryText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preferences.userName,
                                style = MaterialTheme.typography.titleLarge,
                                color = paper.primaryText
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(paper.secondarySurface)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Permanent account name",
                                tint = paper.secondaryText,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Permanent",
                                style = MaterialTheme.typography.labelSmall,
                                color = paper.secondaryText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        ProfileStatItem("Translation", BibleCatalog.translationById(preferences.selectedTranslationId).shortName)
                        ProfileStatItem("Font Size", "${preferences.fontSizeSp.roundToInt()}sp")
                        ProfileStatItem("Bookmarks", "$bookmarkCount")
                        ProfileStatItem("Chapters", "$historyCount")
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                LiquidGlassButton(
                    text = "Open Settings",
                    onClick = {
                        dismissAnimated {
                            onDismiss()
                            onOpenSettings()
                        }
                    },
                    leadingIcon = Icons.Rounded.Settings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_settings_button")
                )
            }
        }
    }
}

@Composable
private fun ProfileStatItem(label: String, value: String) {
    val paper = LocalPaperPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = paper.primaryText
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = paper.secondaryText
        )
    }
}

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onBack: () -> Unit,
    onReaderThemeVariantChange: (ReaderThemeVariant) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onDailyVerseTimeChange: (hour: Int, minute: Int) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val paper = LocalPaperPalette.current
    var showTimePickerDialog by remember { mutableStateOf(false) }
    var showWidgetDialog by remember { mutableStateOf(false) }
    var draftHour by remember(preferences.dailyVerseHour) { mutableIntStateOf(preferences.dailyVerseHour) }
    var draftMinute by remember(preferences.dailyVerseMinute) { mutableIntStateOf(preferences.dailyVerseMinute) }

    val activeNotificationVerse = remember(preferences) {
        DailyVerseNotificationHelper.resolveActiveVerse(preferences)
    }
    val formattedTime = remember(preferences.dailyVerseHour, preferences.dailyVerseMinute) {
        formatDailyTime(preferences.dailyVerseHour, preferences.dailyVerseMinute)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onNotificationsChange(true)
            DailyVerseNotificationHelper.showDailyVerseNotification(context, preferences)
            Toast.makeText(context, "Daily Verse notifications enabled", Toast.LENGTH_SHORT).show()
        } else {
            onNotificationsChange(false)
            Toast.makeText(context, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(onBack = onBack)

    if (showTimePickerDialog) {
        val presetHours = listOf(6 to 0, 7 to 0, 8 to 0, 12 to 0, 18 to 0, 21 to 0)
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            containerColor = paper.surface,
            title = { Text("Daily Verse Time", color = paper.primaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Choose when today's Scripture arrives:",
                        style = MaterialTheme.typography.bodySmall,
                        color = paper.secondaryText
                    )
                    presetHours.forEach { (h, m) ->
                        val isChosen = draftHour == h && draftMinute == m
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isChosen) paper.activeNav else paper.card)
                                .clickable {
                                    draftHour = h
                                    draftMinute = m
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatDailyTime(h, m),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = paper.primaryText
                            )
                            if (isChosen) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = paper.darkAccent)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDailyVerseTimeChange(draftHour, draftMinute)
                        showTimePickerDialog = false
                    }
                ) {
                    Text("Apply", color = paper.darkAccent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerDialog = false }) {
                    Text("Cancel", color = paper.secondaryText)
                }
            }
        )
    }

    if (showWidgetDialog) {
        AlertDialog(
            onDismissRequest = { showWidgetDialog = false },
            containerColor = paper.surface,
            title = { Text("Daily Verse Home Widget", color = paper.primaryText) },
            text = {
                Text(
                    "To add the Holy Word Verse Widget to your Android home screen, touch and hold an empty space on your home screen, choose Widgets, and select Holy Word.",
                    color = paper.secondaryText
                )
            },
            confirmButton = {
                TextButton(onClick = { showWidgetDialog = false }) {
                    Text("Got it", color = paper.darkAccent, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. APPEARANCE (4 Circular Swatches: Dawn, Ember, Paper, Vigil)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSectionHeader(
                    icon = Icons.Rounded.Palette,
                    title = "APPEARANCE"
                )
                PaperCard(
                    shape = RoundedCornerShape(22.dp),
                    containerColor = paper.surface,
                    borderColor = paper.border.copy(alpha = 0.28f),
                    elevation = 3.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReaderThemeVariant.entries.forEach { variant ->
                            val isSelected = preferences.readerThemeVariant == variant
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .background(paper.activeNav.copy(alpha = 0.7f))
                                                .border(1.4.dp, paper.darkAccent, RoundedCornerShape(14.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onReaderThemeVariantChange(variant) }
                                    .padding(vertical = 12.dp, horizontal = 4.dp)
                                    .testTag("theme_swatch_${variant.name.lowercase()}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(variant.swatchColor)
                                        .border(
                                            width = if (isSelected) 2.2.dp else 1.dp,
                                            color = if (isSelected) paper.darkAccent else paper.border.copy(alpha = 0.55f),
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = variant.label,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        fontSize = 12.5.sp
                                    ),
                                    color = if (isSelected) paper.primaryText else paper.secondaryText
                                )
                            }
                        }
                    }
                }
            }

            // 2. DAILY VERSE (Toggle + Time + Embedded Notification Preview + Send Test)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSectionHeader(
                    icon = Icons.Rounded.Notifications,
                    title = "DAILY VERSE"
                )
                PaperCard(
                    shape = RoundedCornerShape(22.dp),
                    containerColor = paper.surface,
                    borderColor = paper.border.copy(alpha = 0.28f),
                    elevation = 3.dp,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Verse of the day",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 15.5.sp
                                        ),
                                        color = paper.primaryText
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Every day at $formattedTime. Tap it to read the whole chapter",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = paper.secondaryText
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = preferences.notificationsEnabled,
                                    onCheckedChange = { wantEnable ->
                                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.POST_NOTIFICATIONS
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                onNotificationsChange(true)
                                            } else {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        } else {
                                            onNotificationsChange(wantEnable)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = paper.onDarkAccent,
                                        checkedTrackColor = paper.darkAccent,
                                        uncheckedThumbColor = paper.surface,
                                        uncheckedTrackColor = paper.secondarySurface
                                    ),
                                    modifier = Modifier.testTag("notifications_switch")
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showTimePickerDialog = true }
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Time",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 15.5.sp
                                        ),
                                        color = paper.primaryText
                                    )
                                    Text(
                                        text = "When the verse arrives",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = paper.secondaryText
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp
                                        ),
                                        color = paper.primaryText
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Choose time",
                                        tint = paper.secondaryText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Embedded Notification Preview Box
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(paper.card)
                                    .border(0.85.dp, paper.border.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_holy_word_fg_1797132480454),
                                    contentDescription = "Holy Word notification icon",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(paper.darkAccent)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Holy Word",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.5.sp
                                            ),
                                            color = paper.primaryText
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = formattedTime,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = paper.secondaryText
                                        )
                                    }
                                    Text(
                                        text = "${activeNotificationVerse.reference} · ${activeNotificationVerse.text}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                        color = paper.secondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        HorizontalDivider(thickness = 0.75.dp, color = paper.subtleBorder)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            DailyVerseNotificationHelper.showDailyVerseNotification(context, preferences)
                                            Toast.makeText(context, "Daily Verse notification sent", Toast.LENGTH_SHORT).show()
                                        } else {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    } else {
                                        DailyVerseNotificationHelper.showDailyVerseNotification(context, preferences)
                                        Toast.makeText(context, "Daily Verse notification sent", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                                .testTag("send_test_notification_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                tint = paper.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Send a test notification",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.5.sp
                                ),
                                color = paper.primaryText
                            )
                        }
                    }
                }
            }

            // 3. VERSE WIDGET (Large 4x2 + Compact 2x2 previews)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSectionHeader(
                    icon = Icons.Rounded.GridView,
                    title = "VERSE WIDGET"
                )
                PaperCard(
                    shape = RoundedCornerShape(22.dp),
                    containerColor = paper.surface,
                    borderColor = paper.border.copy(alpha = 0.28f),
                    elevation = 3.dp,
                    contentPadding = PaddingValues(18.dp),
                    onClick = { showWidgetDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Add to home screen",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.5.sp
                            ),
                            color = paper.primaryText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(paper.card)
                                        .border(0.8.dp, paper.border.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                        .padding(11.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = activeNotificationVerse.reference.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    letterSpacing = 0.8.sp
                                                ),
                                                color = paper.secondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = paper.secondaryText,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                        Text(
                                            text = "“${activeNotificationVerse.text}”",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = ScriptureFontFamily,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp
                                            ),
                                            color = paper.primaryText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "✦ Holy Word",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                            color = paper.secondaryText
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Large · 4×2",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                    color = paper.secondaryText
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(126.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(paper.card)
                                        .border(0.8.dp, paper.border.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                        .padding(11.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = activeNotificationVerse.reference.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.5.sp,
                                                letterSpacing = 0.8.sp
                                            ),
                                            color = paper.secondaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "“${activeNotificationVerse.text}”",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = ScriptureFontFamily,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp
                                            ),
                                            color = paper.primaryText,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "✦ Holy Word",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                            color = paper.secondaryText
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Compact · 2×2",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                    color = paper.secondaryText
                                )
                            }
                        }

                        Text(
                            text = "Shows today's verse, refreshed every morning.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            color = paper.secondaryText
                        )
                    }
                }
            }

            // 4. USER PROFILE (Permanent Account Name + Custom Photo)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSectionHeader(
                    icon = Icons.Rounded.Person,
                    title = "MY PROFILE"
                )
                PaperCard(
                    shape = RoundedCornerShape(22.dp),
                    containerColor = paper.surface,
                    borderColor = paper.border.copy(alpha = 0.28f),
                    elevation = 3.dp,
                    contentPadding = PaddingValues(18.dp),
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_profile_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            val photoFile = preferences.profilePhotoPath
                                .takeIf { it.isNotBlank() }
                                ?.let { File(it) }
                                ?.takeIf { it.exists() }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(paper.secondarySurface)
                                    .border(1.2.dp, paper.darkAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (photoFile != null) {
                                    AsyncImage(
                                        model = photoFile,
                                        contentDescription = "My profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = "Default profile icon",
                                        tint = paper.primaryText,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preferences.userName.ifBlank { "Member" },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = paper.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = paper.secondaryText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Permanent account · Tap to manage photo",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = paper.secondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open profile",
                            tint = paper.secondaryText
                        )
                    }
                }
            }

            // 5. ADMIN PANEL ACCESS (Password Protected)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSectionHeader(
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = "ADMIN PANEL"
                )
                PaperCard(
                    shape = RoundedCornerShape(22.dp),
                    containerColor = paper.surface,
                    borderColor = paper.border.copy(alpha = 0.28f),
                    elevation = 3.dp,
                    contentPadding = PaddingValues(18.dp),
                    onClick = onOpenAdminPanel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_admin_panel_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(paper.darkAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = paper.onDarkAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Admin Controls",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = paper.primaryText
                                )
                                Text(
                                    text = "Password required · Daily Bible Verse, Developer profile & restricted settings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = paper.secondaryText
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Unlock Admin Panel",
                            tint = paper.secondaryText
                        )
                    }
                }
            }

            // 6. DEVELOPERS (Moved to very bottom of Settings)
            DevelopersSection(
                preferences = preferences,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    title: String
) {
    val paper = LocalPaperPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = paper.primaryText,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.8.sp,
                fontSize = 12.sp
            ),
            color = paper.secondaryText
        )
    }
}

private fun formatDailyTime(hour24: Int, minute: Int): String {
    val amPm = if (hour24 >= 12) "PM" else "AM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.US, "%d:%02d %s", hour12, minute, amPm)
}
