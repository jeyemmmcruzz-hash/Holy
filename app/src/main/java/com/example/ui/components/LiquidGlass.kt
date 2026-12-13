package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Shader
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalPaperPalette
import com.example.ui.theme.LocalReducedMotion
import kotlin.math.abs

/**
 * Cached 256x256 organic paper grain shader bitmap for subtle physical-paper texture.
 */
private object PaperGrainTextureCache {
    @Volatile
    private var lightTile: Bitmap? = null

    @Volatile
    private var darkTile: Bitmap? = null

    fun shaderFor(isDark: Boolean): Shader {
        val bitmap = if (isDark) {
            darkTile ?: synchronized(this) {
                darkTile ?: createGrainBitmap(isDark = true).also { darkTile = it }
            }
        } else {
            lightTile ?: synchronized(this) {
                lightTile ?: createGrainBitmap(isDark = false).also { lightTile = it }
            }
        }
        return BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    }

    private fun createGrainBitmap(isDark: Boolean): Bitmap {
        val size = 256
        val pixels = IntArray(size * size)
        var seed = if (isDark) 0x5F3759DF else 0x1A2B3C4D
        for (y in 0 until size) {
            for (x in 0 until size) {
                // Deterministic pseudo-random organic paper mottling + fine fiber noise
                seed = (seed * 1664525 + 1013904223)
                val fine = ((seed ushr 24) and 0xFF) / 255f
                val wave = ((kotlin.math.sin(x * 0.098 + y * 0.049) +
                    kotlin.math.cos(y * 0.073 - x * 0.049)) * 0.25 + 0.5).toFloat()
                val combined = (fine * 0.65f + wave * 0.35f).coerceIn(0f, 1f)
                val alpha = ((abs(combined - 0.5f) * 2f) * 28f).toInt().coerceIn(0, 32)
                val rgb = if (isDark) {
                    if (combined > 0.52f) 0xEE else 0x10
                } else {
                    if (combined > 0.54f) 0xFF else 0x5A
                }
                pixels[y * size + x] = (alpha shl 24) or (rgb shl 16) or (rgb shl 8) or rgb
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }
}

@Composable
fun PaperBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val paper = LocalPaperPalette.current
    val grainBrush = remember(paper.isDark) {
        ShaderBrush(PaperGrainTextureCache.shaderFor(paper.isDark))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(paper.background)
            .drawBehind {
                drawRect(brush = grainBrush, alpha = if (paper.isDark) 0.55f else 0.72f)
            },
        content = content
    )
}

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    PaperBackground(modifier = modifier, content = content)
}

@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 0.85.dp,
    elevation: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val paper = LocalPaperPalette.current
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && onClick != null && isPressed) 0.985f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "paper_card_scale"
    )

    val resolvedBg = containerColor ?: paper.surface
    val resolvedBorder = borderColor ?: paper.border.copy(alpha = if (paper.isDark) 0.55f else 0.42f)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (paper.isDark) 0.45f else 0.11f),
                spotColor = Color.Black.copy(alpha = if (paper.isDark) 0.55f else 0.14f)
            )
            .clip(shape)
            .background(resolvedBg)
            .border(width = borderWidth, color = resolvedBorder, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = paper.darkAccent),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun EditorialBookmarkRibbon(
    isActive: Boolean = true,
    width: Dp = 20.dp,
    height: Dp = 44.dp,
    color: Color? = null,
    modifier: Modifier = Modifier
) {
    val paper = LocalPaperPalette.current
    val ribbonColor = color ?: if (isActive) paper.darkAccent else paper.secondaryText.copy(alpha = 0.55f)
    Canvas(modifier = modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        val notchDepth = w * 0.36f
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h)
            lineTo(w / 2f, h - notchDepth)
            lineTo(0f, h)
            close()
        }
        drawPath(path = path, color = ribbonColor)
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    enableTilt: Boolean = false,
    specularSweep: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val paper = LocalPaperPalette.current
    PaperCard(
        modifier = modifier,
        shape = shape,
        containerColor = if (elevated) paper.surface else paper.card,
        borderColor = paper.border.copy(alpha = if (paper.isDark) 0.55f else 0.42f),
        borderWidth = 0.85.dp,
        elevation = if (elevated) 6.dp else 3.dp,
        contentPadding = contentPadding,
        onClick = onClick,
        content = content
    )
}

@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null,
    accentGradient: Boolean = true
) {
    val paper = LocalPaperPalette.current
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && enabled && isPressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "btn_scale"
    )

    val shape = RoundedCornerShape(16.dp)
    val bgColor = when {
        !enabled -> paper.secondarySurface
        accentGradient -> paper.darkAccent
        else -> paper.surface
    }
    val contentColor = when {
        !enabled -> paper.secondaryText
        accentGradient -> paper.onDarkAccent
        else -> paper.primaryText
    }
    val borderCol = if (accentGradient) paper.darkAccent else paper.border.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
            .shadow(
                elevation = if (enabled) 3.dp else 0.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.12f),
                spotColor = Color.Black.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(bgColor)
            .border(width = 1.dp, color = borderCol, shape = shape)
            .clickable(
                enabled = enabled && !isLoading,
                interactionSource = interactionSource,
                indication = ripple(color = contentColor),
                onClick = onClick
            )
            .padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = contentColor
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor
                )
            }
        }
    }
}

@Composable
fun LiquidGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {}
) {
    val paper = LocalPaperPalette.current
    val shape = RoundedCornerShape(16.dp)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = paper.secondaryText
            )
        },
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = paper.primaryText
                )
            }
        } else null,
        trailingIcon = trailingContent,
        singleLine = singleLine,
        shape = shape,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = paper.primaryText
        ),
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction() },
            onSend = { onImeAction() },
            onSearch = { onImeAction() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = paper.surface,
            unfocusedContainerColor = paper.surface,
            focusedBorderColor = paper.darkAccent,
            unfocusedBorderColor = paper.border.copy(alpha = 0.55f),
            cursorColor = paper.darkAccent
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val paper = LocalPaperPalette.current
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "chip_scale"
    )

    val bgColor by animateColorAsState(
        targetValue = if (selected) paper.darkAccent else paper.secondarySurface,
        animationSpec = tween(180),
        label = "chip_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) paper.onDarkAccent else paper.primaryText,
        animationSpec = tween(180),
        label = "chip_fg"
    )

    val shape = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .background(bgColor)
            .border(
                width = 0.85.dp,
                color = if (selected) paper.darkAccent else paper.border.copy(alpha = 0.35f),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor),
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = contentColor
        )
    }
}

@Composable
fun GlassIconBadge(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = LocalPaperPalette.current.primaryText
) {
    val paper = LocalPaperPalette.current
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (!reducedMotion && isPressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "badge_scale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(size)
            .clip(CircleShape)
            .background(paper.secondarySurface)
            .border(0.85.dp, paper.border.copy(alpha = 0.35f), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = paper.darkAccent),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun LiquidGlassShimmerLine(
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    cornerRadius: Dp = 8.dp
) {
    val paper = LocalPaperPalette.current
    val reducedMotion = LocalReducedMotion.current
    val pulse = if (reducedMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "paper_shimmer")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "shimmer_alpha"
        )
        value
    }

    val color = paper.secondarySurface.copy(alpha = 0.65f + 0.35f * pulse)
    Box(
        modifier = modifier
            .height(height)
            .drawWithContent {
                drawRoundRect(
                    color = color,
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            }
    )
}

@Composable
fun SectionEyebrow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val paper = LocalPaperPalette.current
    Column(modifier = modifier) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.0.sp
            ),
            color = paper.secondaryText
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.titleLarge,
                color = paper.primaryText
            )
        }
    }
}
