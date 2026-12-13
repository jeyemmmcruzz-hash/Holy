package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bible.BibleCatalog
import com.example.data.local.SavedAiAnswerEntity
import com.example.data.network.ConnectivitySnapshot
import com.example.data.network.NetworkMode
import com.example.data.offline.OfflineBibleKnowledge
import com.example.data.preferences.LowDataSetting
import com.example.data.preferences.UserPreferences
import com.example.data.sync.BibleDownloadPack
import com.example.data.sync.DownloadPackState
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.SectionEyebrow
import com.example.ui.theme.LocalGlassPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class OfflineHubSection(val label: String) {
    CONNECTIVITY("Connectivity & Sync"),
    DOWNLOADS("Bible Packs"),
    SAVED_AI("Saved AI"),
    PRAYERS("Prayers")
}

@Composable
fun OfflineHubSheet(
    snapshot: ConnectivitySnapshot,
    preferences: UserPreferences,
    downloadState: DownloadPackState,
    cachedChapterCount: Int,
    pendingSyncCount: Int,
    savedAiAnswers: List<SavedAiAnswerEntity>,
    initialSection: OfflineHubSection = OfflineHubSection.CONNECTIVITY,
    onDismiss: () -> Unit,
    onSetLowDataSetting: (LowDataSetting) -> Unit,
    onSetWifiOnlyDownloads: (Boolean) -> Unit,
    onSetAutoSyncEnabled: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onDownloadPack: (BibleDownloadPack, Boolean) -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteSavedAiAnswer: (String) -> Unit
) {
    val glass = LocalGlassPalette.current
    var activeTab by remember(initialSection) { mutableStateOf(initialSection) }
    val dateFormatter = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    BackHandler(onBack = onDismiss)

    val sheetShape = RoundedCornerShape(32.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (glass.isDark) 0.56f else 0.32f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .shadow(24.dp, sheetShape)
                .clip(sheetShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            glass.glassElevatedFill.copy(alpha = 0.96f),
                            glass.glassMidTint.copy(alpha = 0.94f),
                            glass.glassFillBottom.copy(alpha = 0.92f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
                    shape = sheetShape
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "HYBRID CONNECTIVITY & OFFLINE HUB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = glass.goldAccent
                    )
                    Text(
                        text = snapshot.statusHeadline,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                GlassIconBadge(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close Offline Hub",
                    onClick = onDismiss,
                    size = 42.dp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OfflineHubSection.entries.forEach { tab ->
                    LiquidGlassChip(
                        label = if (tab == OfflineHubSection.SAVED_AI) "${tab.label} (${savedAiAnswers.size})" else tab.label,
                        selected = activeTab == tab,
                        onClick = { activeTab = tab }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    OfflineHubSection.CONNECTIVITY -> {
                        LiquidGlassCard(enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.NetworkCheck,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Active Mode: ${snapshot.mode.name.replace('_', ' ')}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "Network: ${snapshot.transportLabel}\nCloud AI: ${if (snapshot.canUseCloudAi) "Available" else "Unavailable offline (using Offline Knowledge Base)"}\nLocal Bible Cache: $cachedChapterCount chapters saved on device",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val lastSyncText = if (preferences.lastSyncedAt > 0L) {
                                    "Last synced: ${dateFormatter.format(Date(preferences.lastSyncedAt))}"
                                } else {
                                    "Pending automatic sync when online"
                                }
                                Text(
                                    text = "$lastSyncText • Pending queue: $pendingSyncCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.goldAccent
                                )
                                LiquidGlassButton(
                                    text = if (snapshot.mode == NetworkMode.SYNCING) "Synchronizing..." else "Sync Local Data Now",
                                    onClick = onSyncNow,
                                    enabled = snapshot.mode != NetworkMode.SYNCING,
                                    leadingIcon = Icons.Rounded.Sync,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("sync_now_button")
                                )
                            }
                        }

                        LiquidGlassCard(enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.DataSaverOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Low-Data Mode",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "Minimizes network traffic, skips background prefetching, and keeps text prioritized on slow or metered connections.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LowDataSetting.entries.forEach { setting ->
                                        LiquidGlassChip(
                                            label = setting.label,
                                            selected = preferences.lowDataSetting == setting,
                                            onClick = { onSetLowDataSetting(setting) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Wi-Fi Only Bible Downloads", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Prevent large chapter pack downloads over cellular data",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = preferences.wifiOnlyDownloads,
                                        onCheckedChange = onSetWifiOnlyDownloads
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Auto-Sync on Reconnect", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Sync bookmarks, notes, and reading progress when online",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = preferences.autoSyncEnabled,
                                        onCheckedChange = onSetAutoSyncEnabled
                                    )
                                }
                            }
                        }

                        LiquidGlassCard(enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Telecom & Zero-Rating Architecture Readiness",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = glass.goldAccent
                                )
                                Text(
                                    text = "HOLY WORD separates lightweight text-only Scripture endpoints and local offline packs from Cloud AI requests to support potential Globe or Smart sponsored-data compatibility. Free mobile data access is not automatic—it requires an approved telecom partnership, and Cloud AI always requires an active internet connection.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    OfflineHubSection.DOWNLOADS -> {
                        val currentTranslation = BibleCatalog.translationById(preferences.selectedTranslationId)
                        Text(
                            text = "Download chapters for ${currentTranslation.fullName} (${currentTranslation.shortName}) onto local storage. Existing saved data is never removed if a download is paused.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        when (downloadState) {
                            is DownloadPackState.Downloading -> {
                                LiquidGlassCard(elevated = true, enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Downloading ${downloadState.packTitle}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "${downloadState.currentLabel} (${downloadState.completedChapters}/${downloadState.totalChapters} chapters)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        val progress = (downloadState.completedChapters.toFloat() /
                                            downloadState.totalChapters.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(CircleShape)
                                        )
                                        LiquidGlassButton(
                                            text = "Pause / Cancel Download",
                                            onClick = onCancelDownload,
                                            accentGradient = false,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            is DownloadPackState.PausedWifiRequired -> {
                                LiquidGlassCard(enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Wifi, contentDescription = null, tint = glass.goldAccent)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Wi-Fi Required for ${downloadState.packTitle}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        Text(
                                            text = "You are currently on mobile data with Wi-Fi Only Downloads enabled.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        val pack = BibleDownloadPack.entries.firstOrNull { it.title == downloadState.packTitle }
                                            ?: BibleDownloadPack.ESSENTIAL_DEVOTIONAL
                                        LiquidGlassButton(
                                            text = "Download Using Mobile Data",
                                            onClick = { onDownloadPack(pack, true) },
                                            accentGradient = false,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            is DownloadPackState.Completed -> {
                                LiquidGlassCard(enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "${downloadState.packTitle} ready offline (${downloadState.downloadedChapters} new chapters saved).",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            is DownloadPackState.Error -> {
                                LiquidGlassCard(enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = downloadState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            DownloadPackState.Idle -> Unit
                        }

                        BibleDownloadPack.entries.forEach { pack ->
                            LiquidGlassCard(
                                enableTilt = false,
                                contentPadding = PaddingValues(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pack.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = pack.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    LiquidGlassChip(
                                        label = "Download",
                                        selected = true,
                                        icon = Icons.Rounded.CloudDownload,
                                        onClick = { onDownloadPack(pack, false) }
                                    )
                                }
                            }
                        }
                    }

                    OfflineHubSection.SAVED_AI -> {
                        if (savedAiAnswers.isEmpty()) {
                            LiquidGlassCard(enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("No Saved AI Answers Yet", style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap Save on any AI Bible Assistant reply to read it offline anytime.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            savedAiAnswers.forEach { saved ->
                                LiquidGlassCard(enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = saved.sourceLabel.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = glass.goldAccent
                                            )
                                            IconButton(onClick = { onDeleteSavedAiAnswer(saved.id) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete saved answer"
                                                )
                                            }
                                        }
                                        Text(
                                            text = saved.question,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = saved.answer,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OfflineHubSection.PRAYERS -> {
                        SectionEyebrow(title = "PRELOADED PRAYER COLLECTION", subtitle = "Always Available Offline")
                        OfflineBibleKnowledge.prayerCollection.forEach { prayer ->
                            LiquidGlassCard(enableTilt = false, modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.FavoriteBorder,
                                            contentDescription = null,
                                            tint = glass.goldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = prayer.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "${prayer.occasion} • ${prayer.relatedReference}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = prayer.prayerText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
