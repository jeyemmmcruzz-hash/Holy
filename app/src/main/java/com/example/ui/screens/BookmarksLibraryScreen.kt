package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.bible.BibleStudyData
import com.example.data.local.BookmarkEntity
import com.example.data.local.PersonalNoteEntity
import com.example.data.local.VerseHighlightEntity
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassTextField
import com.example.ui.components.PaperCard
import com.example.ui.theme.AppSansFontFamily
import com.example.ui.theme.LocalPaperPalette
import com.example.ui.theme.ScriptureFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class LibraryTab(val label: String) {
    HIGHLIGHTS("Highlights"),
    BOOKMARKS("Bookmarks"),
    NOTES("Notes")
}

@Composable
fun BookmarksLibraryScreen(
    bookmarks: List<BookmarkEntity>,
    highlights: List<VerseHighlightEntity>,
    notes: List<PersonalNoteEntity>,
    defaultBookName: String,
    defaultChapter: Int,
    onOpenPassage: (bookName: String, chapter: Int, verse: Int?) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onRemoveHighlight: (String) -> Unit,
    onSaveNote: (id: String?, bookName: String, chapter: Int, verse: Int?, title: String, content: String) -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val paper = LocalPaperPalette.current
    var activeTab by remember { mutableStateOf(LibraryTab.BOOKMARKS) }
    var filterQuery by remember { mutableStateOf("") }
    var sortNewestFirst by remember { mutableStateOf(true) }
    var showNoteComposer by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<PersonalNoteEntity?>(null) }
    var draftTitle by remember { mutableStateOf("") }
    var draftContent by remember { mutableStateOf("") }
    val dateFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    if (showNoteComposer) {
        AlertDialog(
            onDismissRequest = { showNoteComposer = false },
            containerColor = paper.surface,
            title = {
                Text(
                    text = if (editingNote == null) "New Study Note" else "Edit Study Note",
                    color = paper.primaryText
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidGlassTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        placeholder = "Note title"
                    )
                    LiquidGlassTextField(
                        value = draftContent,
                        onValueChange = { draftContent = it },
                        placeholder = "Write your personal note...",
                        singleLine = false
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (draftTitle.isNotBlank() || draftContent.isNotBlank()) {
                            onSaveNote(
                                editingNote?.id,
                                editingNote?.bookName ?: defaultBookName,
                                editingNote?.chapter ?: defaultChapter,
                                editingNote?.verse,
                                draftTitle,
                                draftContent
                            )
                        }
                        showNoteComposer = false
                    }
                ) {
                    Text("Save", color = paper.darkAccent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteComposer = false }) {
                    Text("Cancel", color = paper.secondaryText)
                }
            }
        )
    }

    val filteredBookmarks = remember(bookmarks, filterQuery, sortNewestFirst) {
        val list = if (filterQuery.isBlank()) bookmarks else bookmarks.filter {
            it.text.contains(filterQuery, ignoreCase = true) ||
                it.bookName.contains(filterQuery, ignoreCase = true)
        }
        if (sortNewestFirst) list.sortedByDescending { it.createdAt } else list.sortedBy { it.bookName }
    }

    val filteredHighlights = remember(highlights, filterQuery, sortNewestFirst) {
        val list = if (filterQuery.isBlank()) highlights else highlights.filter {
            it.text.contains(filterQuery, ignoreCase = true) ||
                it.bookName.contains(filterQuery, ignoreCase = true)
        }
        if (sortNewestFirst) list.sortedByDescending { it.createdAt } else list.sortedBy { it.bookName }
    }

    val filteredNotes = remember(notes, filterQuery, sortNewestFirst) {
        val list = if (filterQuery.isBlank()) notes else notes.filter {
            it.title.contains(filterQuery, ignoreCase = true) ||
                it.content.contains(filterQuery, ignoreCase = true) ||
                it.bookName.contains(filterQuery, ignoreCase = true)
        }
        if (sortNewestFirst) list.sortedByDescending { it.updatedAt } else list.sortedBy { it.bookName }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Spaced "L I B R A R Y" Eyebrow
            Text(
                text = "L I B R A R Y",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 2.0.sp,
                    fontSize = 12.sp
                ),
                color = paper.secondaryText,
                modifier = Modifier.padding(start = 2.dp)
            )

            // 2. Search Pill + Sort + Tag / Add Note Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(23.dp))
                        .background(paper.surface)
                        .border(0.75.dp, paper.subtleBorder, RoundedCornerShape(23.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = paper.secondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (filterQuery.isEmpty()) {
                            Text(
                                text = "Search notes, bookmark...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
                                color = paper.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = filterQuery,
                            onValueChange = { filterQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = AppSansFontFamily,
                                fontSize = 14.5.sp,
                                color = paper.primaryText
                            ),
                            cursorBrush = SolidColor(paper.darkAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("library_search_input")
                        )
                    }
                    if (filterQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { filterQuery = "" },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear filter",
                                tint = paper.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { sortNewestFirst = !sortNewestFirst },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("library_sort_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = if (sortNewestFirst) "Sorted by newest" else "Sorted by book",
                        tint = paper.primaryText.copy(alpha = 0.85f),
                        modifier = Modifier.size(22.dp)
                    )
                }

                IconButton(
                    onClick = {
                        if (activeTab == LibraryTab.NOTES) {
                            editingNote = null
                            draftTitle = ""
                            draftContent = ""
                            showNoteComposer = true
                        } else {
                            activeTab = LibraryTab.NOTES
                            editingNote = null
                            draftTitle = ""
                            draftContent = ""
                            showNoteComposer = true
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("library_add_note_button")
                ) {
                    Icon(
                        imageVector = if (activeTab == LibraryTab.NOTES) Icons.Rounded.Add else Icons.Rounded.Label,
                        contentDescription = "New note or tags",
                        tint = paper.primaryText.copy(alpha = 0.85f),
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // 3. 3-Segment Library Tab Pill Bar (Highlights | Bookmarks | Notes)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(paper.surface)
                    .border(0.75.dp, paper.subtleBorder, RoundedCornerShape(18.dp))
                    .padding(4.dp)
            ) {
                LibraryTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val icon = when (tab) {
                        LibraryTab.HIGHLIGHTS -> Icons.Rounded.Highlight
                        LibraryTab.BOOKMARKS -> Icons.Rounded.Bookmark
                        LibraryTab.NOTES -> Icons.Rounded.Description
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) paper.activeNav else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(vertical = 10.dp, horizontal = 6.dp)
                            .testTag("library_tab_${tab.name.lowercase()}"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) paper.primaryText else paper.secondaryText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = if (selected) paper.primaryText else paper.secondaryText,
                            maxLines = 1
                        )
                    }
                }
            }

            // 4. Tab Body (Empty state or populated list)
            when (activeTab) {
                LibraryTab.HIGHLIGHTS -> {
                    if (filteredHighlights.isEmpty()) {
                        LibraryEmptyState(
                            title = "No highlights yet",
                            description = "Tap a verse while you read, then tap Highlight. Every passage you mark is gathered here."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 104.dp)
                        ) {
                            items(filteredHighlights, key = { it.id }) { hl ->
                                PaperCard(
                                    onClick = { onOpenPassage(hl.bookName, hl.chapter, hl.verse) },
                                    contentPadding = PaddingValues(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${BibleStudyData.abbreviateBook(hl.bookName)} ${hl.chapter}:${hl.verse} · ${hl.translationId.uppercase()}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = paper.primaryText
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = hl.text,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFamily = ScriptureFontFamily
                                                ),
                                                color = paper.primaryText,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(paper.verseHighlightTint)
                                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(onClick = { onRemoveHighlight(hl.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Remove highlight",
                                                tint = paper.secondaryText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                LibraryTab.BOOKMARKS -> {
                    if (filteredBookmarks.isEmpty()) {
                        LibraryEmptyState(
                            title = "No bookmarks yet",
                            description = "Tap a verse while you read, then tap Bookmark. Every verse you save is gathered here."
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 104.dp)
                        ) {
                            items(filteredBookmarks, key = { it.id }) { bm ->
                                PaperCard(
                                    onClick = { onOpenPassage(bm.bookName, bm.chapter, bm.verse) },
                                    contentPadding = PaddingValues(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${bm.bookName} ${bm.chapter}:${bm.verse} · ${bm.translationId.uppercase()}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = paper.primaryText
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "“${bm.text}”",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFamily = ScriptureFontFamily
                                                ),
                                                color = paper.primaryText
                                            )
                                        }
                                        IconButton(onClick = { onRemoveBookmark(bm.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Remove bookmark",
                                                tint = paper.secondaryText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                LibraryTab.NOTES -> {
                    if (filteredNotes.isEmpty()) {
                        LibraryEmptyState(
                            title = "No notes yet",
                            description = "Tap a verse while you read, or write a study note below to save reflections locally.",
                            actionLabel = "Write a Note",
                            onAction = {
                                editingNote = null
                                draftTitle = ""
                                draftContent = ""
                                showNoteComposer = true
                            }
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 104.dp)
                        ) {
                            items(filteredNotes, key = { it.id }) { note ->
                                PaperCard(
                                    onClick = { onOpenPassage(note.bookName, note.chapter, note.verse) },
                                    contentPadding = PaddingValues(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = note.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = paper.primaryText,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = { onDeleteNote(note.id) }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete note",
                                                    tint = paper.secondaryText
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${note.bookName} ${note.chapter}${note.verse?.let { ":$it" } ?: ""} · ${dateFormatter.format(Date(note.updatedAt))}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = paper.secondaryText
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = note.content,
                                            style = MaterialTheme.typography.bodyMedium,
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
    }
}

@Composable
private fun LibraryEmptyState(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val paper = LocalPaperPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Custom drawn editorial page with numbered lines & 3 staggered bookmark ribbons (1:1 match Screenshot 8)
        Box(
            modifier = Modifier
                .size(190.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(18.dp),
                    ambientColor = Color.Black.copy(alpha = 0.12f),
                    spotColor = Color.Black.copy(alpha = 0.16f)
                )
                .clip(RoundedCornerShape(18.dp))
                .background(paper.surface)
                .border(0.9.dp, paper.border.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Top header spine band
                drawRect(
                    color = paper.secondarySurface.copy(alpha = 0.85f),
                    topLeft = Offset.Zero,
                    size = Size(w, 12.dp.toPx())
                )

                // Subtle skeleton verse lines on page
                val startX = 22.dp.toPx()
                val endX = w - 18.dp.toPx()
                val lineYPositions = listOf(0.14f, 0.22f, 0.30f, 0.40f, 0.48f, 0.56f, 0.66f, 0.74f, 0.84f, 0.92f)
                val lineWidths = listOf(0.85f, 0.92f, 0.70f, 0.90f, 0.82f, 0.76f, 0.92f, 0.78f, 0.88f, 0.64f)
                lineYPositions.forEachIndexed { idx, yFrac ->
                    val y = h * yFrac
                    val lineLen = (endX - startX) * lineWidths[idx]
                    drawRoundRect(
                        color = paper.secondarySurface,
                        topLeft = Offset(startX, y),
                        size = Size(lineLen, 3.5.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }

                // Draw 3 hanging swallowtail bookmark ribbons from top edge
                fun drawRibbon(centerX: Float, widthPx: Float, heightPx: Float, color: Color) {
                    val left = centerX - widthPx / 2f
                    val right = centerX + widthPx / 2f
                    val notch = widthPx * 0.34f
                    val path = Path().apply {
                        moveTo(left, 0f)
                        lineTo(right, 0f)
                        lineTo(right, heightPx)
                        lineTo(centerX, heightPx - notch)
                        lineTo(left, heightPx)
                        close()
                    }
                    drawPath(path = path, color = color)
                }

                drawRibbon(w * 0.22f, 18.dp.toPx(), h * 0.80f, paper.darkAccent)
                drawRibbon(w * 0.46f, 15.dp.toPx(), h * 0.60f, paper.secondaryText.copy(alpha = 0.82f))
                drawRibbon(w * 0.66f, 17.dp.toPx(), h * 0.71f, paper.primaryText)
            }

            // Numbered markers 1, 2, 3, 4 on left margin
            Column(
                modifier = Modifier
                    .padding(start = 7.dp, top = 20.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                listOf("1", "2", "3", "4").forEach { num ->
                    Text(
                        text = num,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ScriptureFontFamily,
                            fontSize = 10.sp
                        ),
                        color = paper.primaryText.copy(alpha = 0.72f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.5.sp
            ),
            color = paper.primaryText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            ),
            color = paper.secondaryText,
            textAlign = TextAlign.Center
        )

        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(14.dp))
            LiquidGlassChip(
                label = actionLabel,
                selected = true,
                icon = Icons.Rounded.Add,
                onClick = onAction
            )
        }
    }
}
