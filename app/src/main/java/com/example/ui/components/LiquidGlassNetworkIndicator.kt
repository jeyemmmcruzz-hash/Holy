package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.network.ConnectivitySnapshot
import com.example.data.network.NetworkMode
import com.example.data.sync.DownloadPackState
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.LocalReducedMotion

@Composable
fun LiquidGlassNetworkIndicator(
    snapshot: ConnectivitySnapshot,
    downloadState: DownloadPackState,
    cachedChapterCount: Int,
    pendingSyncCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassPalette.current
    val reducedMotion = LocalReducedMotion.current

    val accentColor by animateColorAsState(
        targetValue = when (snapshot.mode) {
            NetworkMode.ONLINE -> Color(0xFF10B981)
            NetworkMode.OFFLINE -> Color(0xFFF59E0B)
            NetworkMode.LOW_DATA -> Color(0xFF38BDF8)
            NetworkMode.SYNCING -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(280),
        label = "network_accent"
    )

    val rotation = if (snapshot.mode == NetworkMode.SYNCING && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "sync_spin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sync_angle"
        )
        angle
    } else {
        0f
    }

    val badgeLabel = when (snapshot.mode) {
        NetworkMode.ONLINE -> "ONLINE"
        NetworkMode.OFFLINE -> "OFFLINE"
        NetworkMode.LOW_DATA -> "LOW DATA"
        NetworkMode.SYNCING -> "SYNCING"
    }

    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    ambientColor = accentColor.copy(alpha = 0.16f),
                    spotColor = Color.Black.copy(alpha = if (glass.isDark) 0.45f else 0.10f)
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(glass.glassElevatedFill, glass.glassMidTint, glass.glassFillBottom)
                    )
                )
                .drawBehind {
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, glass.glassHighlight, Color.Transparent)
                        ),
                        start = Offset(size.width * 0.10f, 1.2f),
                        end = Offset(size.width * 0.90f, 1.2f),
                        strokeWidth = 2f
                    )
                }
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.48f),
                            glass.glassBorderTop,
                            accentColor.copy(alpha = 0.28f)
                        )
                    ),
                    shape = shape
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 9.dp)
                .testTag("network_status_indicator")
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
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = if (glass.isDark) 0.22f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val icon = when (snapshot.mode) {
                            NetworkMode.ONLINE -> Icons.Rounded.CloudDone
                            NetworkMode.OFFLINE -> Icons.Rounded.CloudOff
                            NetworkMode.LOW_DATA -> Icons.Rounded.DataSaverOn
                            NetworkMode.SYNCING -> Icons.Rounded.Sync
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = badgeLabel,
                            tint = accentColor,
                            modifier = Modifier
                                .size(16.dp)
                                .graphicsLayer { rotationZ = rotation }
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    AnimatedContent(
                        targetState = snapshot.mode to snapshot.statusHeadline,
                        transitionSpec = {
                            fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                        },
                        label = "network_headline"
                    ) { (_, headline) ->
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = badgeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = accentColor
                                )
                                Text(
                                    text = " • ${snapshot.transportLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (pendingSyncCount > 0) accentColor.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (pendingSyncCount > 0) "$pendingSyncCount sync" else "$cachedChapterCount ch",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (pendingSyncCount > 0) accentColor else MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(visible = downloadState is DownloadPackState.Downloading) {
                if (downloadState is DownloadPackState.Downloading) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        val progress = (downloadState.completedChapters.toFloat() /
                            downloadState.totalChapters.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Downloading ${downloadState.packTitle}: ${downloadState.currentLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${downloadState.completedChapters}/${downloadState.totalChapters}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.goldAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }
    }
}
