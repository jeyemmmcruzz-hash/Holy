package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bible.BibleBook
import com.example.data.bible.BibleCatalog
import com.example.data.bible.BibleStudyData
import com.example.data.preferences.UserPreferences
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassShimmerLine
import com.example.ui.components.PaperCard
import com.example.ui.theme.AppSansFontFamily
import com.example.ui.theme.LocalPaperPalette
import com.example.viewmodel.SearchUiState

private enum class SearchModeTab {
    TOPIC,
    MATCHES
}

@Composable
fun SearchScreen(
    searchQuery: String,
    searchState: SearchUiState,
    selectedBook: BibleBook,
    selectedChapter: Int,
    preferences: UserPreferences,
    onSearchQueryChange: (String) -> Unit,
    onSelectTranslation: (String) -> Unit,
    onOpenVerse: (bookName: String, chapter: Int, verse: Int?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val paper = LocalPaperPalette.current
    val currentTranslation = remember(preferences.selectedTranslationId) {
        BibleCatalog.translationById(preferences.selectedTranslationId)
    }

    var showTranslationMenu by remember { mutableStateOf(false) }
    var showPassagePicker by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(SearchModeTab.MATCHES) }
    var selectedTopicCategory by remember { mutableStateOf("All") }
    var preferTopicTab by remember { mutableStateOf(false) }

    // Smart default active segment when query changes (Matches vs Topic)
    LaunchedEffect(searchQuery, searchState) {
        if (searchState is SearchUiState.Results) {
            val hasTopic = searchState.topicGroup != null
            val hasMatches = searchState.verses.isNotEmpty()
            selectedTab = when {
                preferTopicTab && hasTopic -> {
                    preferTopicTab = false
                    SearchModeTab.TOPIC
                }
                hasTopic && !hasMatches -> SearchModeTab.TOPIC
                hasTopic && searchQuery.trim().contains(" ") -> SearchModeTab.TOPIC
                hasMatches -> SearchModeTab.MATCHES
                hasTopic -> SearchModeTab.TOPIC
                else -> SearchModeTab.MATCHES
            }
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
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Open Search Header (<-  🔍  Query  ×)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (searchQuery.isNotBlank()) {
                            onSearchQueryChange("")
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = paper.primaryText
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = paper.primaryText,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search Rapture, Judgment Day, Peace...",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = paper.secondaryText
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = AppSansFontFamily,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Normal,
                            color = paper.primaryText
                        ),
                        cursorBrush = SolidColor(paper.darkAccent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchQueryChange(searchQuery) }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_screen_input")
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("search_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = paper.primaryText.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 2. Translation Selector Card
            Box {
                PaperCard(
                    shape = RoundedCornerShape(18.dp),
                    containerColor = paper.surface,
                    borderColor = paper.border.copy(alpha = 0.25f),
                    elevation = 3.dp,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                    onClick = { showTranslationMenu = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_translation_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = paper.primaryText.copy(alpha = 0.75f),
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${currentTranslation.fullName} · ${currentTranslation.language}",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp
                                ),
                                color = paper.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(paper.secondarySurface)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = currentTranslation.shortName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.5.sp
                                    ),
                                    color = paper.primaryText
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = paper.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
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
                                if (searchQuery.isNotBlank()) {
                                    onSearchQueryChange(searchQuery)
                                }
                            }
                        )
                    }
                }
            }

            // 3. Pick a Passage Card
            PaperCard(
                shape = RoundedCornerShape(18.dp),
                containerColor = paper.surface,
                borderColor = paper.border.copy(alpha = 0.25f),
                elevation = 3.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                onClick = { showPassagePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pick_passage_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(paper.secondarySurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Book,
                                contentDescription = null,
                                tint = paper.primaryText.copy(alpha = 0.78f),
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Pick a passage",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                ),
                                color = paper.primaryText
                            )
                            Text(
                                text = "· Book · Chapter · Verse",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                                color = paper.secondaryText
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Open passage picker",
                        tint = paper.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // 4. Search Results / Quick Topics
            when {
                searchQuery.isBlank() -> {
                    val filteredTopics = remember(selectedTopicCategory) {
                        if (selectedTopicCategory == "All") {
                            BibleStudyData.topics
                        } else {
                            BibleStudyData.topics.filter { it.category == selectedTopicCategory }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 104.dp)
                    ) {
                        item {
                            Text(
                                text = "POPULAR TOPICS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.8.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = paper.secondaryText
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "Rapture",
                                    "Final Judgment Day",
                                    "Second Coming of Christ",
                                    "Peace",
                                    "Holy spirit",
                                    "Anxiety",
                                    "Faith",
                                    "Salvation & Grace",
                                    "Prayer & Fasting",
                                    "Love & Forgiveness"
                                ).forEach { topic ->
                                    LiquidGlassChip(
                                        label = topic,
                                        selected = false,
                                        onClick = {
                                            preferTopicTab = true
                                            onSearchQueryChange(topic)
                                        }
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "COMPLETE BIBLE TOPICS (${filteredTopics.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.6.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = paper.secondaryText
                                )
                                Text(
                                    text = "${BibleStudyData.topics.size} total",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = paper.secondaryText
                                )
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BibleStudyData.topicCategories.forEach { category ->
                                    LiquidGlassChip(
                                        label = category,
                                        selected = selectedTopicCategory == category,
                                        onClick = { selectedTopicCategory = category }
                                    )
                                }
                            }
                        }

                        items(filteredTopics, key = { "directory_${it.topicTitle}" }) { topic ->
                            PaperCard(
                                shape = RoundedCornerShape(16.dp),
                                containerColor = paper.surface,
                                borderColor = paper.border.copy(alpha = 0.25f),
                                elevation = 2.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                onClick = {
                                    preferTopicTab = true
                                    onSearchQueryChange(topic.topicTitle)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("topic_card_${topic.topicTitle.lowercase().replace(" ", "_")}")
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = topic.topicTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 15.5.sp
                                            ),
                                            color = paper.primaryText,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(paper.secondarySurface)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "${topic.passages.size} verses",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                ),
                                                color = paper.primaryText
                                            )
                                        }
                                    }

                                    Text(
                                        text = topic.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.2.sp,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = paper.secondaryText
                                    )

                                    if (topic.summary.isNotBlank()) {
                                        Text(
                                            text = topic.summary,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp
                                            ),
                                            color = paper.secondaryText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Text(
                                        text = topic.passages.take(3).joinToString(" · ") { it.shortRef },
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = paper.primaryText.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                searchState is SearchUiState.Searching -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        repeat(4) {
                            LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.32f), height = 13.dp)
                            LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.95f), height = 16.dp)
                            LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.75f), height = 16.dp)
                        }
                    }
                }

                searchState is SearchUiState.Error -> {
                    Text(
                        text = searchState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                searchState is SearchUiState.Results -> {
                    val topicGroup = searchState.topicGroup
                    val verses = searchState.verses
                    val matchingBooks = searchState.matchingBooks
                    val hasBoth = topicGroup != null && verses.isNotEmpty()

                    val summaryText = when {
                        verses.isNotEmpty() -> "Found ${verses.size} matches in ${currentTranslation.shortName}"
                        topicGroup != null -> "Found ${topicGroup.reportedCount} topic passages"
                        matchingBooks.isNotEmpty() -> "Found ${matchingBooks.size} matching books"
                        else -> "No matches found in ${currentTranslation.shortName}"
                    }

                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = paper.secondaryText
                    )

                    if (hasBoth && topicGroup != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(paper.secondarySurface)
                                .padding(2.dp)
                        ) {
                            val isTopicSelected = selectedTab == SearchModeTab.TOPIC
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isTopicSelected) paper.darkAccent else androidx.compose.ui.graphics.Color.Transparent)
                                    .clickable { selectedTab = SearchModeTab.TOPIC }
                                    .padding(vertical = 10.dp)
                                    .testTag("search_tab_topic"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Topic  ${topicGroup.reportedCount}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isTopicSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 13.5.sp
                                    ),
                                    color = if (isTopicSelected) paper.onDarkAccent else paper.secondaryText
                                )
                            }

                            val isMatchesSelected = selectedTab == SearchModeTab.MATCHES
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isMatchesSelected) paper.darkAccent else androidx.compose.ui.graphics.Color.Transparent)
                                    .clickable { selectedTab = SearchModeTab.MATCHES }
                                    .padding(vertical = 10.dp)
                                    .testTag("search_tab_matches"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Matches  ${verses.size}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isMatchesSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 13.5.sp
                                    ),
                                    color = if (isMatchesSelected) paper.onDarkAccent else paper.secondaryText
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 104.dp)
                    ) {
                        if (selectedTab == SearchModeTab.TOPIC && topicGroup != null) {
                            item {
                                Column {
                                    Text(
                                        text = "T O P I C  ·  ${topicGroup.category.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.6.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ),
                                        color = paper.secondaryText
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = topicGroup.topicTitle,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 18.sp
                                        ),
                                        color = paper.primaryText
                                    )
                                    if (topicGroup.summary.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = topicGroup.summary,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 13.5.sp,
                                                lineHeight = 19.sp
                                            ),
                                            color = paper.secondaryText
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${topicGroup.passages.size} complete passages",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = paper.secondaryText
                                    )
                                    val otherTopics = searchState.relatedTopics.filter {
                                        it.topicTitle != topicGroup.topicTitle
                                    }
                                    if (otherTopics.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            otherTopics.forEach { related ->
                                                LiquidGlassChip(
                                                    label = related.topicTitle,
                                                    selected = false,
                                                    onClick = {
                                                        preferTopicTab = true
                                                        onSearchQueryChange(related.topicTitle)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            items(topicGroup.passages, key = { "topic_${it.shortRef}" }) { passage ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onOpenVerse(passage.bookName, passage.chapter, passage.verseStart)
                                        }
                                        .padding(vertical = 2.dp)
                                ) {
                                    Text(
                                        text = passage.shortRef,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp
                                        ),
                                        color = paper.secondaryText
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = passage.text,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 15.sp,
                                            lineHeight = 22.sp
                                        ),
                                        color = paper.primaryText
                                    )
                                }
                            }
                        } else {
                            if (verses.isNotEmpty()) {
                                item {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Exact matches for “${searchQuery.trim()}”",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp
                                            ),
                                            color = paper.primaryText.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = "${verses.size}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                            color = paper.secondaryText
                                        )
                                    }
                                }

                                items(
                                    verses,
                                    key = { "match_${it.translationId}_${it.bookName}_${it.chapter}_${it.verse}" }
                                ) { verse ->
                                    val abbr = "${BibleStudyData.abbreviateBook(verse.bookName)} ${verse.chapter}:${verse.verse}"
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onOpenVerse(verse.bookName, verse.chapter, verse.verse)
                                            }
                                            .padding(vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = abbr,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp
                                            ),
                                            color = paper.secondaryText
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = highlightSearchMatch(
                                                text = verse.text,
                                                query = searchQuery.trim(),
                                                highlightBg = paper.highlightFill
                                            ),
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = 15.sp,
                                                lineHeight = 22.sp
                                            ),
                                            color = paper.primaryText
                                        )
                                    }
                                }
                            }

                            if (matchingBooks.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "BOOKS",
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                                        color = paper.secondaryText
                                    )
                                }
                                items(matchingBooks, key = { "book_${it.number}" }) { book ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(paper.surface)
                                            .border(0.75.dp, paper.subtleBorder, RoundedCornerShape(12.dp))
                                            .clickable { onOpenVerse(book.name, 1, null) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = book.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = paper.primaryText
                                        )
                                        Text(
                                            text = "${book.chapters} chapters ›",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = paper.secondaryText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                else -> Unit
            }
        }

        if (showPassagePicker) {
            BookChapterPickerOverlay(
                initialBook = selectedBook,
                initialChapter = selectedChapter,
                onSelectBookChapter = { book, ch ->
                    showPassagePicker = false
                    onOpenVerse(book.name, ch, null)
                },
                onDismiss = { showPassagePicker = false }
            )
        }
    }
}

private fun highlightSearchMatch(
    text: String,
    query: String,
    highlightBg: androidx.compose.ui.graphics.Color
) = buildAnnotatedString {
    if (query.isBlank()) {
        append(text)
        return@buildAnnotatedString
    }
    val lowerText = text.lowercase()
    val lowerQuery = query.lowercase()
    var startIndex = 0
    while (startIndex < text.length) {
        val matchIdx = lowerText.indexOf(lowerQuery, startIndex)
        if (matchIdx < 0) {
            append(text.substring(startIndex))
            break
        }
        if (matchIdx > startIndex) {
            append(text.substring(startIndex, matchIdx))
        }
        withStyle(SpanStyle(background = highlightBg)) {
            append(text.substring(matchIdx, matchIdx + lowerQuery.length))
        }
        startIndex = matchIdx + lowerQuery.length
    }
}
