package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassShimmerLine
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.ScriptureFontFamily
import com.example.viewmodel.DailyGospelUiState

@Composable
fun DailyGospelScreen(
    gospelState: DailyGospelUiState,
    fontSizeSp: Float,
    shouldMinimizeData: Boolean = false,
    onNextGospelReading: () -> Unit,
    onResetTodaysGospel: () -> Unit,
    onRetry: () -> Unit,
    onReadFullChapter: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val glass = LocalGlassPalette.current
    val reducedMotion = LocalReducedMotion.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DAILY GOSPEL",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = ScriptureFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Matthew • Mark • Luke • John",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LiquidGlassChip(
                    label = "Next Reading",
                    selected = true,
                    icon = Icons.Rounded.SwapHoriz,
                    onClick = onNextGospelReading,
                    modifier = Modifier.testTag("next_gospel_button")
                )
            }

            AnimatedContent(
                targetState = gospelState,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(120)) togetherWith fadeOut(tween(120))
                    } else {
                        (fadeIn(tween(300, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.97f, animationSpec = tween(300))) togetherWith
                            fadeOut(tween(200))
                    }
                },
                contentKey = { state ->
                    when (state) {
                        is DailyGospelUiState.Loading -> "loading"
                        is DailyGospelUiState.Error -> "error"
                        is DailyGospelUiState.Success -> "${state.data.reference}_${state.data.isAiLoading}_${state.data.reflection != null}"
                    }
                },
                label = "daily_gospel_transition"
            ) { state ->
                when (state) {
                    is DailyGospelUiState.Loading -> {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Fetching verified Gospel Scripture...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.92f), height = 18.dp)
                                LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.86f), height = 18.dp)
                                LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.68f), height = 18.dp)
                            }
                        }
                    }

                    is DailyGospelUiState.Error -> {
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                LiquidGlassButton(
                                    text = "Retry",
                                    onClick = onRetry,
                                    leadingIcon = Icons.Rounded.Refresh
                                )
                            }
                        }
                    }

                    is DailyGospelUiState.Success -> {
                        val data = state.data
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            LiquidGlassCard(
                                elevated = true,
                                specularSweep = true,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (!shouldMinimizeData) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_gospel_banner_1797132481416),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .matchParentSize()
                                                .alpha(if (glass.isDark) 0.14f else 0.18f)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f))
                                                    .border(
                                                        0.8.dp,
                                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.32f),
                                                        RoundedCornerShape(50)
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.VerifiedUser,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = stringResource(R.string.scripture_verified_label),
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                            }

                                            GlassIconBadge(
                                                icon = Icons.Rounded.Share,
                                                contentDescription = "Share Daily Gospel",
                                                onClick = {
                                                    val text = "${data.title} — ${data.reference} (${data.translationName})\n\n${data.scriptureText}\n\nShared via HOLY WORD"
                                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, text)
                                                    }
                                                    context.startActivity(Intent.createChooser(intent, "Share Gospel"))
                                                },
                                                size = 42.dp
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Text(
                                            text = "Gospel according to ${data.gospelAuthor}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = glass.goldAccent
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = data.title,
                                            style = MaterialTheme.typography.headlineLarge.copy(
                                                fontFamily = ScriptureFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${data.reference} • ${data.translationName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Text(
                                            text = data.scriptureText,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = ScriptureFontFamily,
                                                fontSize = fontSizeSp.sp,
                                                lineHeight = (fontSizeSp * 1.52f).sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            LiquidGlassChip(
                                                label = "Read Full Chapter",
                                                selected = true,
                                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                                onClick = { onReadFullChapter(data.gospelAuthor, data.chapter) }
                                            )
                                            LiquidGlassChip(
                                                label = "Today's Gospel",
                                                selected = false,
                                                onClick = onResetTodaysGospel
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (data.isOfflineFallback) glass.goldAccent else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = data.reflectionSource.uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.sp
                                        ),
                                        color = if (data.isOfflineFallback) glass.goldAccent else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (data.isOfflineFallback) {
                                            "Offline Gospel Study Resource • Connect online for live Cloud AI reflection"
                                        } else {
                                            stringResource(R.string.ai_disclaimer_label)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            when {
                                data.isAiLoading -> {
                                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(
                                                    text = "Composing Gospel summary, reflection, and prayer...",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.95f), height = 14.dp)
                                            LiquidGlassShimmerLine(modifier = Modifier.fillMaxWidth(0.78f), height = 14.dp)
                                        }
                                    }
                                }

                                data.aiError != null -> {
                                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Column {
                                            Text(
                                                text = data.aiError,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            LiquidGlassButton(
                                                text = "Retry AI Reflection",
                                                onClick = onRetry,
                                                leadingIcon = Icons.Rounded.Refresh
                                            )
                                        }
                                    }
                                }

                                data.reflection != null -> {
                                    val r = data.reflection
                                    ReflectionSectionCard(
                                        title = "Gospel Summary",
                                        body = r.gospelSummary,
                                        icon = Icons.AutoMirrored.Rounded.MenuBook
                                    )
                                    ReflectionSectionCard(
                                        title = "Explanation of the Message",
                                        body = r.messageExplanation,
                                        icon = Icons.Rounded.Lightbulb
                                    )
                                    ReflectionSectionCard(
                                        title = "Main Lesson",
                                        body = r.mainLesson,
                                        icon = Icons.Rounded.AutoAwesome
                                    )
                                    ReflectionSectionCard(
                                        title = "Spiritual Reflection",
                                        body = r.spiritualReflection,
                                        icon = Icons.Rounded.Spa
                                    )
                                    ReflectionSectionCard(
                                        title = "Practical Application in Everyday Life",
                                        body = r.practicalApplication,
                                        icon = Icons.Rounded.VolunteerActivism
                                    )
                                    LiquidGlassCard(
                                        elevated = true,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Rounded.FavoriteBorder,
                                                    contentDescription = null,
                                                    tint = glass.goldAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Closing Prayer",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = glass.goldAccent
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = r.closingPrayer,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontFamily = ScriptureFontFamily,
                                                    fontSize = 19.sp,
                                                    lineHeight = 27.sp,
                                                    fontStyle = FontStyle.Italic
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReflectionSectionCard(
    title: String,
    body: String,
    icon: ImageVector
) {
    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
