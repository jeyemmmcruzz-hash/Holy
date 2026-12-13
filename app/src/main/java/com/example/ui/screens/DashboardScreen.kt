package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.bible.BibleCatalog
import com.example.data.bible.BibleStudyData
import com.example.data.bible.BibleVerseItem
import com.example.data.offline.OfflineBibleKnowledge
import com.example.data.preferences.UserPreferences
import com.example.ui.components.EditorialBookmarkRibbon
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassShimmerLine
import com.example.ui.components.PaperCard
import com.example.ui.theme.AppSansFontFamily
import com.example.ui.theme.LocalPaperPalette
import com.example.ui.theme.ScriptureFontFamily
import com.example.viewmodel.DailyVerseUiState
import java.time.LocalDate

@Composable
fun DashboardScreen(
    preferences: UserPreferences,
    verseState: DailyVerseUiState,
    isDailyVerseBookmarked: Boolean,
    continueVersePreview: String?,
    cachedChapterCount: Int,
    pendingSyncCount: Int,
    onToggleDailyVerseBookmark: (BibleVerseItem) -> Unit,
    onShuffleDailyVerse: () -> Unit,
    onOpenDailyVerseInReader: (String, Int, Int) -> Unit,
    onContinueReading: () -> Unit,
    onRandomChapter: () -> Unit,
    onOpenTranslationGallery: () -> Unit,
    onOpenAudioBooks: () -> Unit,
    onOpenPremiumBooks: () -> Unit,
    onOpenDailyGospel: () -> Unit,
    onOpenAssistant: () -> Unit,
    onOpenOfflineHub: () -> Unit,
    onOpenProfile: () -> Unit,
    onRetryVerse: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paper = LocalPaperPalette.current
    val context = LocalContext.current
    val dayOfMonth = remember { LocalDate.now().dayOfMonth }
    val transShort = remember(preferences.selectedTranslationId) {
        BibleCatalog.translationById(preferences.selectedTranslationId).shortName
    }

    val resolvedContinuePreview = remember(
        continueVersePreview,
        preferences.lastReadBook,
        preferences.lastReadChapter,
        preferences.lastReadVerse,
        preferences.selectedTranslationId
    ) {
        if (!continueVersePreview.isNullOrBlank()) {
            continueVersePreview
        } else {
            OfflineBibleKnowledge.starterScriptureVerses.firstOrNull {
                it.bookName.equals(preferences.lastReadBook, ignoreCase = true) &&
                    it.chapter == preferences.lastReadChapter &&
                    it.verse == preferences.lastReadVerse &&
                    it.translationId.equals(preferences.selectedTranslationId, ignoreCase = true)
            }?.text
                ?: OfflineBibleKnowledge.starterScriptureVerses.firstOrNull {
                    it.bookName.equals(preferences.lastReadBook, ignoreCase = true) &&
                        it.chapter == preferences.lastReadChapter &&
                        it.verse == preferences.lastReadVerse
                }?.text
                ?: "And it came to pass after this, that Joash was minded to repair the house of the Lord."
        }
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
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. VERSE OF THE DAY CARD (1:1 Match with Screenshot 2)
            PaperCard(
                shape = RoundedCornerShape(26.dp),
                containerColor = paper.surface,
                borderColor = paper.border.copy(alpha = 0.25f),
                borderWidth = 0.8.dp,
                elevation = 7.dp,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verse_of_the_day_card")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = 20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 34.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(paper.secondarySurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$dayOfMonth",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontFamily = AppSansFontFamily
                                    ),
                                    color = paper.primaryText
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = stringResource(R.string.verse_of_the_day),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.6.sp,
                                    fontSize = 11.5.sp
                                ),
                                color = paper.secondaryText
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        AnimatedContent(
                            targetState = verseState,
                            transitionSpec = {
                                fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith
                                    fadeOut(tween(150))
                            },
                            contentKey = { it::class },
                            label = "votd_content"
                        ) { state ->
                            when (state) {
                                is DailyVerseUiState.Loading -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.94f), height = 22.dp)
                                        LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.88f), height = 22.dp)
                                        LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.66f), height = 22.dp)
                                    }
                                }

                                is DailyVerseUiState.Error -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = state.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        LiquidGlassButton(
                                            text = "Retry",
                                            onClick = onRetryVerse,
                                            leadingIcon = Icons.Rounded.Refresh,
                                            accentGradient = false
                                        )
                                    }
                                }

                                is DailyVerseUiState.Success -> {
                                    val data = state.data
                                    val verseItem = BibleVerseItem(
                                        bookName = data.bookName,
                                        chapter = data.chapter,
                                        verse = data.verseStart,
                                        text = data.scriptureText,
                                        translationId = preferences.selectedTranslationId,
                                        translationName = data.translationName
                                    )
                                    Column {
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(
                                                    SpanStyle(
                                                        color = paper.mutedGlyph,
                                                        fontWeight = FontWeight.Normal,
                                                        fontSize = 26.sp
                                                    )
                                                ) {
                                                    append("“ ")
                                                }
                                                withStyle(
                                                    SpanStyle(
                                                        color = paper.primaryText,
                                                        fontWeight = FontWeight.Normal
                                                    )
                                                ) {
                                                    append(data.scriptureText)
                                                }
                                            },
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontFamily = ScriptureFontFamily,
                                                fontSize = 21.5.sp,
                                                lineHeight = 32.sp
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    onOpenDailyVerseInReader(
                                                        data.bookName,
                                                        data.chapter,
                                                        data.verseStart
                                                    )
                                                }
                                        )

                                        Spacer(modifier = Modifier.height(22.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${data.reference} · $transShort",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.5.sp
                                                ),
                                                color = paper.primaryText.copy(alpha = 0.85f),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable {
                                                        onOpenDailyVerseInReader(
                                                            data.bookName,
                                                            data.chapter,
                                                            data.verseStart
                                                        )
                                                    }
                                            )

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .clickable(onClick = onShuffleDailyVerse)
                                                    .padding(start = 6.dp)
                                                    .testTag("shuffle_verse_button")
                                            ) {
                                                Text(
                                                    text = "Tap for another verse",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontSize = 12.5.sp
                                                    ),
                                                    color = paper.secondaryText
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(paper.secondarySurface),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Shuffle,
                                                        contentDescription = "Another verse",
                                                        tint = paper.primaryText,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bookmark ribbon pinned to the top-right edge
                    val currentVerseData = (verseState as? DailyVerseUiState.Success)?.data
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 24.dp)
                            .defaultMinSize(minWidth = 36.dp, minHeight = 48.dp)
                            .clickable(enabled = currentVerseData != null) {
                                currentVerseData?.let { data ->
                                    onToggleDailyVerseBookmark(
                                        BibleVerseItem(
                                            bookName = data.bookName,
                                            chapter = data.chapter,
                                            verse = data.verseStart,
                                            text = data.scriptureText,
                                            translationId = preferences.selectedTranslationId,
                                            translationName = data.translationName
                                        )
                                    )
                                }
                            }
                            .testTag("votd_bookmark_ribbon"),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        EditorialBookmarkRibbon(
                            isActive = true,
                            width = 21.dp,
                            height = 42.dp,
                            color = if (isDailyVerseBookmarked) paper.primaryText else paper.darkAccent
                        )
                    }
                }
            }

            // 2. CONTINUE READING CARD (1:1 Match with Screenshot 2)
            PaperCard(
                shape = RoundedCornerShape(18.dp),
                containerColor = paper.surface,
                borderColor = paper.border.copy(alpha = 0.72f),
                borderWidth = 0.9.dp,
                elevation = 2.dp,
                contentPadding = PaddingValues(0.dp),
                onClick = onContinueReading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("continue_reading_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${preferences.lastReadBook} ${preferences.lastReadChapter}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp
                                ),
                                color = paper.primaryText
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Continue reading",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp
                                    ),
                                    color = paper.secondaryText
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = paper.secondaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "Verse ${preferences.lastReadVerse} · $transShort",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            color = paper.secondaryText
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "“${resolvedContinuePreview.trimEnd('.')}....”",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = ScriptureFontFamily,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            ),
                            color = paper.primaryText.copy(alpha = 0.78f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Thin bottom reading progress bar matching screenshot
                    val totalChaptersInBook = BibleCatalog.findBook(preferences.lastReadBook)?.chapters ?: 36
                    val progressFraction = (preferences.lastReadChapter.toFloat() / totalChaptersInBook.toFloat())
                        .coerceIn(0.14f, 1f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(paper.secondarySurface.copy(alpha = 0.55f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction * 0.35f)
                                .height(3.dp)
                                .background(paper.darkAccent)
                        )
                    }
                }
            }

            // 3. EXPLORE 2x2 GRID (1:1 Match with Screenshot 2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Explore",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = paper.primaryText.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 2.dp, start = 2.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Random Chapter Card
                    ExploreFeatureCard(
                        title = "Random chapter",
                        subtitle = "Let the Word find you",
                        darkIconBadge = true,
                        onClick = onRandomChapter,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("explore_random_chapter"),
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = null,
                                tint = paper.onDarkAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        decorativeArt = {
                            SparklesDecoration(color = paper.secondaryText.copy(alpha = 0.65f))
                        }
                    )

                    // Translation Gallery Card
                    ExploreFeatureCard(
                        title = "Translation Gallery",
                        subtitle = "Download offline translations",
                        darkIconBadge = false,
                        onClick = onOpenTranslationGallery,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("explore_translation_gallery"),
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = paper.primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        decorativeArt = {
                            MultilingualGlyphsDecoration(color = paper.secondaryText.copy(alpha = 0.72f))
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Audio Books Card
                    ExploreFeatureCard(
                        title = "Audio Books",
                        subtitle = "Hear the gospel",
                        darkIconBadge = false,
                        onClick = onOpenAudioBooks,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("explore_audio_books"),
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = paper.primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        decorativeArt = {
                            AudioWaveformDecoration(color = paper.secondaryText.copy(alpha = 0.45f))
                        }
                    )

                    // Premium Books Card (opens Daily Gospel & Christian Books / AI Study)
                    ExploreFeatureCard(
                        title = "Premium Books",
                        subtitle = "Christianity-related books",
                        darkIconBadge = false,
                        onClick = onOpenPremiumBooks,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("explore_premium_books"),
                        iconContent = {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = paper.primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        decorativeArt = {
                            BookSpinesDecoration(color = paper.secondaryText.copy(alpha = 0.55f))
                        }
                    )
                }
            }

            // 4. SECONDARY EDITORIAL STUDY SECTION (Below Fold - Preserves AI Study, Daily Gospel & Offline Hub)
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Study & Companion",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = paper.primaryText.copy(alpha = 0.85f),
                modifier = Modifier.padding(start = 2.dp)
            )

            PaperCard(
                shape = RoundedCornerShape(18.dp),
                containerColor = paper.surface,
                borderColor = paper.border.copy(alpha = 0.45f),
                contentPadding = PaddingValues(16.dp),
                onClick = onOpenAssistant,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_assistant_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(paper.darkAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = paper.onDarkAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Bible Study Assistant",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = paper.primaryText
                        )
                        Text(
                            text = "Ask about verses, chapters, or theology online & offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = paper.secondaryText
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = paper.secondaryText
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PaperCard(
                    shape = RoundedCornerShape(18.dp),
                    containerColor = paper.surface,
                    borderColor = paper.border.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = onOpenDailyGospel,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_daily_gospel_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(paper.secondarySurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = paper.primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Daily Gospel",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = paper.primaryText
                            )
                            Text(
                                text = "Guided reading",
                                style = MaterialTheme.typography.bodySmall,
                                color = paper.secondaryText
                            )
                        }
                    }
                }

                PaperCard(
                    shape = RoundedCornerShape(18.dp),
                    containerColor = paper.surface,
                    borderColor = paper.border.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_profile_card")
                ) {
                    Column {
                        Text(
                            text = preferences.userName.ifBlank { "My Profile" },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = paper.primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Profile & photo",
                            style = MaterialTheme.typography.bodySmall,
                            color = paper.secondaryText
                        )
                    }
                }

                PaperCard(
                    shape = RoundedCornerShape(18.dp),
                    containerColor = paper.surface,
                    borderColor = paper.border.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(14.dp),
                    onClick = onOpenOfflineHub,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_offline_hub_card")
                ) {
                    Column {
                        Text(
                            text = "Offline Hub",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = paper.primaryText
                        )
                        Text(
                            text = "$cachedChapterCount ch · $pendingSyncCount sync",
                            style = MaterialTheme.typography.bodySmall,
                            color = paper.secondaryText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreFeatureCard(
    title: String,
    subtitle: String,
    darkIconBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit,
    decorativeArt: @Composable () -> Unit
) {
    val paper = LocalPaperPalette.current
    PaperCard(
        shape = RoundedCornerShape(20.dp),
        containerColor = paper.surface,
        borderColor = paper.border.copy(alpha = 0.72f),
        borderWidth = 0.9.dp,
        elevation = 2.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 128.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (darkIconBadge) paper.darkAccent else paper.secondarySurface),
                    contentAlignment = Alignment.Center
                ) {
                    iconContent()
                }

                Box(
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    decorativeArt()
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                ),
                color = paper.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = paper.secondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SparklesDecoration(color: Color) {
    Canvas(modifier = Modifier.size(width = 58.dp, height = 46.dp)) {
        fun drawFourPointStar(center: Offset, radius: Float, starColor: Color) {
            val inner = radius * 0.28f
            val path = Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x + inner, center.y - inner)
                lineTo(center.x + radius, center.y)
                lineTo(center.x + inner, center.y + inner)
                lineTo(center.x, center.y + radius)
                lineTo(center.x - inner, center.y + inner)
                lineTo(center.x - radius, center.y)
                lineTo(center.x - inner, center.y - inner)
                close()
            }
            drawPath(path, color = starColor)
        }
        drawFourPointStar(Offset(size.width * 0.56f, size.height * 0.24f), 8.dp.toPx(), color)
        drawFourPointStar(Offset(size.width * 0.86f, size.height * 0.68f), 5.dp.toPx(), color.copy(alpha = 0.7f))
        drawFourPointStar(Offset(size.width * 0.25f, size.height * 0.84f), 3.dp.toPx(), color.copy(alpha = 0.55f))
    }
}

@Composable
private fun MultilingualGlyphsDecoration(color: Color) {
    Box(modifier = Modifier.size(width = 86.dp, height = 50.dp)) {
        Text("א", fontSize = 10.sp, color = color, modifier = Modifier.offset(x = 2.dp, y = 2.dp))
        Text("文", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = color.copy(alpha = 0.9f), modifier = Modifier.offset(x = 34.dp, y = 0.dp))
        Text("Ω", fontSize = 12.sp, color = color, modifier = Modifier.offset(x = 66.dp, y = 1.dp))
        Text("6", fontSize = 10.sp, color = color.copy(alpha = 0.8f), modifier = Modifier.offset(x = 0.dp, y = 22.dp))
        Text("अ", fontSize = 12.sp, color = color, modifier = Modifier.offset(x = 30.dp, y = 22.dp))
        Text("ع", fontSize = 12.sp, color = color, modifier = Modifier.offset(x = 72.dp, y = 20.dp))
        Text("த", fontSize = 10.sp, color = color.copy(alpha = 0.85f), modifier = Modifier.offset(x = 20.dp, y = 38.dp))
        Text("한", fontSize = 13.sp, color = color, modifier = Modifier.offset(x = 50.dp, y = 34.dp))
    }
}

@Composable
private fun AudioWaveformDecoration(color: Color) {
    Canvas(modifier = Modifier.size(width = 76.dp, height = 46.dp)) {
        val heights = listOf(0.28f, 0.52f, 0.85f, 0.42f, 0.78f, 0.34f, 0.65f, 0.48f)
        val barWidth = 4.dp.toPx()
        val gap = (size.width - barWidth * heights.size) / (heights.size - 1).coerceAtLeast(1)
        val bottomY = size.height * 0.90f
        val maxBarH = size.height * 0.82f
        heights.forEachIndexed { idx, frac ->
            val h = maxBarH * frac
            val x = idx * (barWidth + gap)
            drawRoundRect(
                color = color,
                topLeft = Offset(x, bottomY - h),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
private fun BookSpinesDecoration(color: Color) {
    Canvas(modifier = Modifier.size(width = 88.dp, height = 48.dp)) {
        val baseY = size.height * 0.88f
        // Hairline shelf
        drawLine(
            color = color.copy(alpha = 0.35f),
            start = Offset(0f, baseY),
            end = Offset(size.width, baseY),
            strokeWidth = 1.2.dp.toPx()
        )
        // Left slanted spine
        rotate(degrees = 14f, pivot = Offset(size.width * 0.42f, baseY)) {
            drawRoundRect(
                color = color.copy(alpha = 0.72f),
                topLeft = Offset(size.width * 0.35f, baseY - 34.dp.toPx()),
                size = Size(7.5.dp.toPx(), 34.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
        // Tall middle spine
        drawRoundRect(
            color = color.copy(alpha = 0.90f),
            topLeft = Offset(size.width * 0.52f, baseY - 40.dp.toPx()),
            size = Size(7.dp.toPx(), 40.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        // Shorter right spine
        drawRoundRect(
            color = color.copy(alpha = 0.45f),
            topLeft = Offset(size.width * 0.66f, baseY - 30.dp.toPx()),
            size = Size(7.dp.toPx(), 30.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        // Far right accent spine
        drawRoundRect(
            color = color.copy(alpha = 0.62f),
            topLeft = Offset(size.width * 0.81f, baseY - 36.dp.toPx()),
            size = Size(6.dp.toPx(), 36.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
    }
}
