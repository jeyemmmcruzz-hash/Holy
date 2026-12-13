package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SavedAiAnswerEntity
import com.example.data.network.ConnectivitySnapshot
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassShimmerLine
import com.example.ui.components.LiquidGlassTextField
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.ScriptureFontFamily
import com.example.viewmodel.AssistantMessage

@Composable
fun BibleAssistantScreen(
    messages: List<AssistantMessage>,
    isGenerating: Boolean,
    suggestedPrompts: List<String>,
    connectivitySnapshot: ConnectivitySnapshot,
    savedAnswers: List<SavedAiAnswerEntity>,
    onSendMessage: (String) -> Unit,
    onSaveAnswer: (String) -> Unit,
    onOpenSavedAnswers: () -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val glass = LocalGlassPalette.current
    val reducedMotion = LocalReducedMotion.current

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (connectivitySnapshot.canUseCloudAi) "AI BIBLE ASSISTANT" else "OFFLINE ASSISTANT",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = ScriptureFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (connectivitySnapshot.canUseCloudAi) {
                                "Cloud AI active • Biblical explanations & Scripture"
                            } else {
                                "Offline mode • Preloaded Bible knowledge & local search"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (connectivitySnapshot.canUseCloudAi) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                glass.goldAccent
                            }
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlassChip(
                        label = "Saved (${savedAnswers.size})",
                        selected = savedAnswers.isNotEmpty(),
                        icon = Icons.Rounded.Bookmark,
                        onClick = onOpenSavedAnswers,
                        modifier = Modifier.testTag("assistant_saved_chip")
                    )

                    if (messages.isNotEmpty()) {
                        GlassIconBadge(
                            icon = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear conversation",
                            onClick = onClearChat,
                            size = 44.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (messages.isEmpty()) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    item {
                        LiquidGlassCard(
                            elevated = true,
                            specularSweep = true,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = if (connectivitySnapshot.canUseCloudAi) {
                                        "Ask About God's Word"
                                    } else {
                                        "Offline Bible Assistant Active"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (connectivitySnapshot.canUseCloudAi) {
                                        "Explore verse meanings, chapter context, teachings of Jesus, and biblical wisdom. Cloud AI explanations are clearly separated from verified Scripture references."
                                    } else {
                                        "Cloud AI requires an internet connection. Right now, HOLY WORD answers from your preloaded Christian FAQs, Gospel explanations, prayer collection, and locally cached Bible verses."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "SUGGESTED QUESTIONS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = glass.goldAccent
                        )
                    }

                    items(suggestedPrompts) { prompt ->
                        LiquidGlassCard(
                            onClick = { onSendMessage(prompt) },
                            enableTilt = false,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        if (msg.isUser) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 320.dp)
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = 22.dp,
                                                topEnd = 22.dp,
                                                bottomStart = 22.dp,
                                                bottomEnd = 6.dp
                                            )
                                        )
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.82f)
                                                )
                                            )
                                        )
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                LiquidGlassCard(
                                    enableTilt = false,
                                    contentPadding = PaddingValues(16.dp),
                                    shape = RoundedCornerShape(
                                        topStart = 22.dp,
                                        topEnd = 22.dp,
                                        bottomStart = 6.dp,
                                        bottomEnd = 22.dp
                                    ),
                                    modifier = Modifier.widthIn(max = 460.dp)
                                ) {
                                    Column {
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
                                                    imageVector = if (msg.isOfflineFallback) Icons.Rounded.CloudOff else Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = when {
                                                        msg.isError -> MaterialTheme.colorScheme.error
                                                        msg.isOfflineFallback -> glass.goldAccent
                                                        else -> MaterialTheme.colorScheme.primary
                                                    },
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (msg.isError) "ASSISTANT NOTICE" else msg.sourceLabel.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = when {
                                                        msg.isError -> MaterialTheme.colorScheme.error
                                                        msg.isOfflineFallback -> glass.goldAccent
                                                        else -> MaterialTheme.colorScheme.primary
                                                    }
                                                )
                                            }

                                            if (!msg.isStreaming && !msg.isError && msg.text.isNotBlank()) {
                                                LiquidGlassChip(
                                                    label = if (msg.isSaved) "Saved" else "Save",
                                                    selected = msg.isSaved,
                                                    icon = if (msg.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                    onClick = { onSaveAnswer(msg.id) }
                                                )
                                            }
                                        }

                                        if (msg.referenceTag.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = msg.referenceTag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        if (msg.text.isBlank() && msg.isStreaming) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Text(
                                                        text = if (connectivitySnapshot.canUseCloudAi) {
                                                            "Searching Scripture context..."
                                                        } else {
                                                            "Searching offline Bible resources..."
                                                        },
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.88f), height = 13.dp)
                                            }
                                        } else {
                                            Text(
                                                text = msg.text,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = if (msg.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val sendInteraction = remember { MutableInteractionSource() }
            val sendPressed by sendInteraction.collectIsPressedAsState()
            val sendScale by animateFloatAsState(
                targetValue = if (!reducedMotion && sendPressed && inputText.isNotBlank()) 0.90f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "send_scale"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = "Ask about a Bible verse or topic...",
                    imeAction = ImeAction.Send,
                    onImeAction = {
                        if (inputText.isNotBlank() && !isGenerating) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("assistant_input")
                )

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .graphicsLayer {
                            scaleX = sendScale
                            scaleY = sendScale
                        }
                        .clip(CircleShape)
                        .background(
                            if (inputText.isNotBlank() && !isGenerating) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            }
                        )
                        .border(1.dp, glass.glassBorderTop, CircleShape)
                        .clickable(
                            enabled = inputText.isNotBlank() && !isGenerating,
                            interactionSource = sendInteraction,
                            indication = ripple(bounded = true, color = MaterialTheme.colorScheme.onPrimary)
                        ) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                        .testTag("assistant_send_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send question",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}
