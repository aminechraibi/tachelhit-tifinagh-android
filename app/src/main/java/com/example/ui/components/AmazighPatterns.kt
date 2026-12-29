package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldTertiary
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.RoyalBlueDarkHeader
import com.example.ui.theme.RoyalBluePrimary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Returns the header bar blue matching the active theme luminance.
 */
@Composable
fun headerBarColor(): Color {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    return if (isDark) RoyalBlueDarkHeader else RoyalBluePrimary
}

/**
 * Solid edge-to-edge Royal Blue top header bar matching the reference design.
 * Automatically reserves status bar height and aligns icons with 48.dp touch targets.
 */
@Composable
fun TachelhitHeaderBar(
    title: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    subtitle: String? = null
) {
    Surface(
        color = headerBarColor(),
        contentColor = Color.White,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                leading()
            } else {
                Spacer(Modifier.width(12.dp))
            }

            if (subtitle != null) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            } else {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                )
            }

            if (trailing != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing
                )
            }
        }
    }
}

/**
 * Circular Moroccan/Amazigh emblem badge echoing the top-right badge on the Home header.
 */
@Composable
fun AmazighStarEmblem(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFC1272D))
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.56f)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val r = this.size.minDimension / 2f
            val path = Path()
            val starOrder = listOf(0, 2, 4, 1, 3)
            starOrder.forEachIndexed { idx, pointIdx ->
                val angle = -PI / 2.0 + pointIdx * 2.0 * PI / 5.0
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(
                path = path,
                color = Color(0xFF007A3D),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Stylized Atlas Mountains illustration drawn cleanly in Compose Canvas for the Welcome banner.
 */
@Composable
fun AtlasMountainsIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 68.dp, height = 46.dp)) {
        val w = size.width
        val h = size.height

        // Soft sky glow
        drawRoundRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFDCEBFF), Color(0xFFEFF5FF))
            ),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
        )

        // Back peak
        val backPeak = Path().apply {
            moveTo(w * 0.04f, h * 0.88f)
            lineTo(w * 0.34f, h * 0.24f)
            lineTo(w * 0.64f, h * 0.88f)
            close()
        }
        drawPath(backPeak, color = Color(0xFF7CA4C8))

        // Tall central snow-capped Atlas peak
        val centerPeak = Path().apply {
            moveTo(w * 0.24f, h * 0.90f)
            lineTo(w * 0.56f, h * 0.14f)
            lineTo(w * 0.92f, h * 0.90f)
            close()
        }
        drawPath(centerPeak, color = Color(0xFF567EA8))

        // Snow cap
        val snowCap = Path().apply {
            moveTo(w * 0.48f, h * 0.33f)
            lineTo(w * 0.56f, h * 0.14f)
            lineTo(w * 0.65f, h * 0.33f)
            lineTo(w * 0.58f, h * 0.29f)
            lineTo(w * 0.52f, h * 0.35f)
            close()
        }
        drawPath(snowCap, color = Color.White)

        // Front green Souss foothills
        val hillLeft = Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.72f)
            quadraticTo(w * 0.22f, h * 0.50f, w * 0.48f, h * 0.80f)
            lineTo(w * 0.48f, h)
            close()
        }
        drawPath(hillLeft, color = Color(0xFF39A96B))

        val hillRight = Path().apply {
            moveTo(w * 0.34f, h)
            quadraticTo(w * 0.68f, h * 0.55f, w, h * 0.70f)
            lineTo(w, h)
            close()
        }
        drawPath(hillRight, color = Color(0xFF23915A))
    }
}

/**
 * Stylized Royal Blue audio waveform bars shown beside the big Play button.
 */
@Composable
fun AudioWaveformBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = RoyalBlueBright
) {
    val heights = listOf(0.28f, 0.52f, 0.35f, 0.78f, 0.95f, 0.60f, 0.42f, 0.85f, 0.58f, 0.34f, 0.72f, 0.48f, 0.90f, 0.55f, 0.30f, 0.64f, 0.38f)
    val transition = rememberInfiniteTransition(label = "waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Canvas(
        modifier = modifier
            .height(42.dp)
            .fillMaxWidth()
    ) {
        val count = heights.size
        val gap = size.width / (count * 1.9f)
        val barWidth = (size.width - gap * (count - 1)) / count
        val midY = size.height / 2f

        heights.forEachIndexed { i, base ->
            val factor = if (isPlaying) {
                (0.45f + 0.55f * ((sin(phase + i * 0.65f) + 1f) / 2f))
            } else {
                1f
            }
            val barH = (size.height * base * factor).coerceAtLeast(5.dp.toPx())
            val x = i * (barWidth + gap)
            drawRoundRect(
                color = barColor.copy(alpha = if (isPlaying) 1f else 0.78f),
                topLeft = Offset(x, midY - barH / 2f),
                size = Size(barWidth.coerceAtLeast(2.5.dp.toPx()), barH),
                cornerRadius = CornerRadius(barWidth, barWidth)
            )
        }
    }
}

/**
 * Circular emerald checkmark badge used in Match Game & Handwriting completion cards.
 */
@Composable
fun SuccessCheckBadge(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    badgeColor: Color = EmeraldTertiary
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(badgeColor)
            .border(1.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = "Completed",
            tint = Color.White,
            modifier = Modifier.size(size * 0.65f)
        )
    }
}

/**
 * Clean minimal divider matching the updated crisp aesthetic.
 */
@Composable
fun AmazighDiamondDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant,
    accentColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
    height: Dp = 14.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val midY = size.height / 2f
        val dRadius = size.height * 0.34f
        val center = size.width / 2f

        drawLine(
            color = color,
            start = Offset(0f, midY),
            end = Offset(center - dRadius * 2.4f, midY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = color,
            start = Offset(center + dRadius * 2.4f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )

        val diamond = Path().apply {
            moveTo(center, midY - dRadius)
            lineTo(center + dRadius * 1.15f, midY)
            lineTo(center, midY + dRadius)
            lineTo(center - dRadius * 1.15f, midY)
            close()
        }
        drawPath(diamond, color = accentColor, style = Stroke(width = 1.4.dp.toPx()))
        drawCircle(color = accentColor, radius = 2.dp.toPx(), center = Offset(center, midY))
        drawCircle(color = color, radius = 1.8.dp.toPx(), center = Offset(center - dRadius * 1.85f, midY))
        drawCircle(color = color, radius = 1.8.dp.toPx(), center = Offset(center + dRadius * 1.85f, midY))
    }
}

/**
 * Decorative subtle diamond lattice watermark for optional accent cards.
 */
@Composable
fun AmazighLatticeWatermark(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.08f)
) {
    Canvas(modifier = modifier) {
        val step = 34.dp.toPx()
        val stroke = Stroke(width = 1.dp.toPx())
        var x = -step
        while (x < size.width + step) {
            var y = -step
            while (y < size.height + step) {
                val path = Path().apply {
                    moveTo(x, y - step / 2f)
                    lineTo(x + step / 2f, y)
                    lineTo(x, y + step / 2f)
                    lineTo(x - step / 2f, y)
                    close()
                }
                drawPath(path, color = color, style = stroke)
                y += step
            }
            x += step
        }
    }
}
