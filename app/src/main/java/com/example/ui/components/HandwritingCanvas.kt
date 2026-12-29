package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.StrokePath
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.extraCopyFor
import com.example.ui.theme.PeriwinkleBorder
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.TifinaghFontFamily

enum class WritingStage(val label: String, val helper: String) {
    OBSERVE("Observe", "Watch the stroke sequence before writing."),
    TRACE("Trace", "Trace the letter, then write it yourself."),
    COPY("Copy", "Look at the reference beside you and write freely."),
    RECALL("Recall", "No guide! Write the letter from memory, then check.")
}

/**
 * Guided handwriting canvas styled after Panel 3:
 * periwinkle prompt banner, dotted light-blue guide path, bright blue progress marker,
 * centered Reset / Check pills, and completed glyph preview card with emerald checkmark badge.
 */
@Composable
fun HandwritingPracticePanel(
    glyph: String,
    letterName: String,
    strokes: List<StrokePath>,
    modifier: Modifier = Modifier,
    initialStage: WritingStage = WritingStage.TRACE,
    reducedMotion: Boolean = false,
    onPracticeCompleted: (stage: WritingStage) -> Unit
) {
    val strings = LocalAppStrings.current
    val extra = extraCopyFor(LocalAppLanguage.current)
    var stage by remember(glyph) { mutableStateOf(initialStage) }
    var showCompareOverlay by remember(glyph) { mutableStateOf(false) }
    var strokeWidthDp by remember { mutableFloatStateOf(10f) }
    var replayTrigger by remember { mutableIntStateOf(0) }
    var checked by remember(glyph, stage) { mutableStateOf(false) }

    val drawnPaths = remember(glyph, stage) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(glyph, stage) { mutableStateOf<List<Offset>>(emptyList()) }

    val animProgress = remember { Animatable(1f) }
    LaunchedEffect(glyph, stage, replayTrigger) {
        if ((stage == WritingStage.OBSERVE || replayTrigger > 0) && !reducedMotion) {
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = (strokes.size * 700).coerceAtLeast(900), easing = LinearEasing)
            )
        } else {
            animProgress.snapTo(1f)
        }
    }

    val guideColor = Color(0xFFC4D1EB)
    val inkColor = MaterialTheme.colorScheme.primary
    val markerColor = RoyalBlueBright
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val textMeasurer = rememberTextMeasurer()

    Column(modifier = modifier.fillMaxWidth()) {
        // Soft periwinkle instruction banner with pencil icon (Panel 3)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.width(12.dp))
                val helperText = when (stage) {
                    WritingStage.OBSERVE -> extra.stageObserveHelp
                    WritingStage.TRACE -> strings.writeLetterSubtitle
                    WritingStage.COPY -> extra.stageCopyHelp
                    WritingStage.RECALL -> extra.stageRecallHelp
                }
                Text(
                    text = helperText,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Stage picker chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WritingStage.entries.forEach { item ->
                val chipLabel = when (item) {
                    WritingStage.OBSERVE -> extra.stageObserve
                    WritingStage.TRACE -> extra.stageTrace
                    WritingStage.COPY -> extra.stageCopy
                    WritingStage.RECALL -> extra.stageRecall
                }
                FilterChip(
                    selected = stage == item,
                    onClick = {
                        stage = item
                        showCompareOverlay = false
                    },
                    label = {
                        Text(
                            text = chipLabel,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("write_stage_${item.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (stage == WritingStage.COPY) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, PeriwinkleBorder),
                    modifier = Modifier
                        .weight(0.45f)
                        .aspectRatio(1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = glyph,
                                fontFamily = TifinaghFontFamily,
                                fontSize = 56.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = letterName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Clean White Drawing Surface
            Box(
                modifier = Modifier
                    .weight(if (stage == WritingStage.COPY) 0.75f else 1f)
                    .aspectRatio(if (stage == WritingStage.COPY) 1f else 1.15f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(surfaceColor)
                    .border(1.5.dp, borderColor, RoundedCornerShape(22.dp))
                    .testTag("handwriting_canvas")
                    .pointerInput(stage, glyph) {
                        if (stage != WritingStage.OBSERVE) {
                            detectTapGestures { offset ->
                                drawnPaths.add(listOf(offset))
                                checked = false
                            }
                        }
                    }
                    .pointerInput(stage, glyph) {
                        if (stage != WritingStage.OBSERVE) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    currentStroke = listOf(start)
                                    checked = false
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentStroke = currentStroke + change.position
                                },
                                onDragEnd = {
                                    if (currentStroke.isNotEmpty()) {
                                        drawnPaths.add(currentStroke)
                                        currentStroke = emptyList()
                                    }
                                },
                                onDragCancel = { currentStroke = emptyList() }
                            )
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val side = minOf(w, h) * 0.80f
                    val ox = (w - side) / 2f
                    val oy = (h - side) / 2f

                    // Subtle alignment crosshairs
                    drawLine(
                        color = gridColor,
                        start = Offset(w / 2f, 16.dp.toPx()),
                        end = Offset(w / 2f, h - 16.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )
                    drawLine(
                        color = gridColor,
                        start = Offset(16.dp.toPx(), h / 2f),
                        end = Offset(w - 16.dp.toPx(), h / 2f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    )

                    val shouldShowGuide = stage == WritingStage.OBSERVE ||
                        stage == WritingStage.TRACE ||
                        showCompareOverlay

                    if (shouldShowGuide) {
                        val totalStrokes = strokes.size.coerceAtLeast(1)
                        val progressValue = if (stage == WritingStage.OBSERVE || showCompareOverlay) {
                            animProgress.value * totalStrokes
                        } else {
                            totalStrokes.toFloat()
                        }

                        strokes.forEachIndexed { idx, stroke ->
                            val strokeFrac = (progressValue - idx).coerceIn(0f, 1f)
                            if (strokeFrac <= 0f) return@forEachIndexed

                            val pts = stroke.points.map { Offset(ox + it.x * side, oy + it.y * side) }
                            val activeGuideColor = if (stage == WritingStage.OBSERVE || showCompareOverlay) {
                                markerColor.copy(alpha = if (showCompareOverlay) 0.50f else 0.92f)
                            } else {
                                guideColor
                            }

                            if (stroke.isDot && pts.isNotEmpty()) {
                                drawCircle(
                                    color = activeGuideColor,
                                    radius = 12.dp.toPx() * strokeFrac,
                                    center = pts.first()
                                )
                            } else if (pts.size >= 2) {
                                val path = Path().apply {
                                    moveTo(pts.first().x, pts.first().y)
                                    val count = ((pts.size - 1) * strokeFrac).toInt().coerceAtLeast(1)
                                    for (i in 1..minOf(count, pts.lastIndex)) {
                                        lineTo(pts[i].x, pts[i].y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = activeGuideColor,
                                    style = Stroke(
                                        width = if (stage == WritingStage.TRACE) 13.dp.toPx() else 9.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = if (stage == WritingStage.TRACE && !showCompareOverlay) {
                                            PathEffect.dashPathEffect(floatArrayOf(2f, 24f))
                                        } else null
                                    )
                                )
                            }

                            // Crisp blue start marker dot
                            if (pts.isNotEmpty() && !showCompareOverlay) {
                                val start = pts.first()
                                drawCircle(color = Color.White, radius = 12.dp.toPx(), center = start)
                                drawCircle(color = markerColor, radius = 10.dp.toPx(), center = start)
                                val labelLayout = textMeasurer.measure(
                                    text = "${idx + 1}",
                                    style = TextStyle(
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                drawText(
                                    textLayoutResult = labelLayout,
                                    topLeft = Offset(
                                        start.x - labelLayout.size.width / 2f,
                                        start.y - labelLayout.size.height / 2f
                                    )
                                )
                            }
                        }
                    }

                    // User's Royal Blue ink strokes
                    val drawWidth = strokeWidthDp.dp.toPx()
                    (drawnPaths + listOf(currentStroke)).forEach { pts ->
                        if (pts.size == 1) {
                            drawCircle(color = inkColor, radius = drawWidth * 0.65f, center = pts.first())
                        } else if (pts.size >= 2) {
                            val path = Path().apply {
                                moveTo(pts.first().x, pts.first().y)
                                pts.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(
                                path = path,
                                color = inkColor,
                                style = Stroke(
                                    width = drawWidth,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Centered Reset & Check pill buttons matching Panel 3
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = {
                    drawnPaths.clear()
                    currentStroke = emptyList()
                    checked = false
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("write_clear_button")
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = strings.resetLabel, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(strings.resetLabel)
            }

            if (stage == WritingStage.OBSERVE) {
                Button(
                    onClick = { replayTrigger++ },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("write_replay_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.replayLabel)
                }
            } else {
                Button(
                    onClick = {
                        checked = true
                        onPracticeCompleted(stage)
                    },
                    enabled = drawnPaths.isNotEmpty(),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("write_mark_done_button")
                ) {
                    Icon(Icons.Rounded.Check, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.checkLabel)
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        // Secondary utility controls row (Compare overlay, Undo, Brush)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (stage != WritingStage.OBSERVE) {
                OutlinedButton(
                    onClick = {
                        showCompareOverlay = !showCompareOverlay
                        if (showCompareOverlay) replayTrigger++
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("write_compare_button")
                ) {
                    Icon(Icons.Outlined.Compare, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showCompareOverlay) strings.hideGuideLabel else strings.compareLabel)
                }
            }

            Spacer(Modifier.weight(1f))

            if (stage != WritingStage.OBSERVE) {
                Text(
                    text = strings.brushLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = strokeWidthDp,
                    onValueChange = { strokeWidthDp = it },
                    valueRange = 6f..18f,
                    modifier = Modifier
                        .width(100.dp)
                        .padding(horizontal = 6.dp)
                )
            }

            IconButton(
                onClick = {
                    if (drawnPaths.isNotEmpty()) {
                        drawnPaths.removeAt(drawnPaths.lastIndex)
                        checked = false
                    }
                },
                enabled = drawnPaths.isNotEmpty(),
                modifier = Modifier.testTag("write_undo_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = extra.undoStrokeDesc)
            }
        }

        // Bottom target reference glyph preview card with emerald checkmark (Panel 3!)
        AnimatedVisibility(visible = checked || stage == WritingStage.TRACE || stage == WritingStage.OBSERVE) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(
                    1.5.dp,
                    if (checked) MaterialTheme.colorScheme.tertiary else PeriwinkleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 18.dp)
                ) {
                    Text(
                        text = glyph,
                        fontFamily = TifinaghFontFamily,
                        fontSize = 68.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    if (checked) {
                        SuccessCheckBadge(
                            size = 28.dp,
                            modifier = Modifier.align(Alignment.TopEnd)
                        )
                    }
                }
            }
        }
    }
}
