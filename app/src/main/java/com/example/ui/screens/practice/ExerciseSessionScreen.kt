package com.example.ui.screens.practice

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ExerciseKind
import com.example.domain.model.ExercisePrompt
import com.example.domain.model.SkillType
import com.example.ui.components.HandwritingPracticePanel
import com.example.ui.components.ProgressRing
import com.example.ui.components.SuccessCheckBadge
import com.example.ui.components.TachelhitHeaderBar
import com.example.ui.components.WritingStage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.extraCopyFor
import com.example.ui.i18n.localized
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.localizedText
import com.example.ui.theme.GoldStar
import com.example.ui.theme.PeriwinkleBorder
import com.example.ui.theme.TealTrack
import com.example.ui.theme.TifinaghFontFamily
import kotlinx.coroutines.delay

@Composable
fun ExerciseSessionScreen(
    kind: ExerciseKind,
    prompts: List<ExercisePrompt>,
    isPlayingAudioId: String?,
    defaultSlowAudio: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onPlayAudio: (String, String, Boolean) -> Unit,
    onRecordAttempt: (String, SkillType, ExerciseKind, Boolean, Long, ConfidenceLevel?) -> Unit,
    onMarkWritingDone: (String, ConfidenceLevel?) -> Unit,
    onRetry: () -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val extra = extraCopyFor(lang)
    val locKind = kind.localized(lang)

    if (prompts.isEmpty()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TachelhitHeaderBar(
                    title = locKind.funName,
                    leading = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, extra.back, tint = Color.White)
                        }
                    }
                )
            }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text(extra.noExercisesYet)
            }
        }
        return
    }

    var currentIndex by remember(prompts) { mutableIntStateOf(0) }
    var correctCount by remember(prompts) { mutableIntStateOf(0) }
    var finished by remember(prompts) { mutableStateOf(false) }

    var selectedOptionId by remember(currentIndex, prompts) { mutableStateOf<String?>(null) }
    var stepCompleted by remember(currentIndex, prompts) { mutableStateOf(false) }
    var stepWasCorrect by remember(currentIndex, prompts) { mutableStateOf(false) }
    var startTimeMs by remember(currentIndex, prompts) { mutableLongStateOf(System.currentTimeMillis()) }

    var remainingSeconds by remember(currentIndex, prompts) { mutableIntStateOf(12) }
    LaunchedEffect(currentIndex, prompts, stepCompleted, finished) {
        if (kind.isTimed && !stepCompleted && !finished) {
            remainingSeconds = 12
            while (remainingSeconds > 0 && !stepCompleted) {
                delay(1000L)
                remainingSeconds--
            }
        }
    }

    val currentPrompt = prompts.getOrNull(currentIndex)
    val isMatchGame = kind == ExerciseKind.MATCH_PAIRS

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TachelhitHeaderBar(
                title = if (isMatchGame) strings.matchGameTitle else locKind.funName,
                subtitle = if (!finished && !isMatchGame) "${currentIndex + 1} / ${prompts.size}" else null,
                leading = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("exercise_back_button")
                        ) {
                            Icon(
                                if (isMatchGame) Icons.Rounded.EmojiEvents else Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = extra.back,
                                tint = if (isMatchGame) GoldStar else Color.White
                            )
                        }
                    }
                },
                trailing = {
                    Row(
                        modifier = Modifier.padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Score",
                            tint = GoldStar,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$correctCount",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (finished || currentPrompt == null) {
                SessionSummaryView(
                    title = if (isMatchGame) strings.matchGameTitle else locKind.funName,
                    correct = correctCount,
                    total = prompts.size,
                    onRetry = onRetry,
                    onDone = onBack
                )
            } else {
                val locPrompt = currentPrompt.localizedText(lang)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!isMatchGame) {
                        item {
                            LinearProgressIndicator(
                                progress = { (currentIndex + if (stepCompleted) 1 else 0).toFloat() / prompts.size },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = TealTrack
                            )
                        }
                    }

                    // Instruction Banner (Panel 4 crisp pill header for Match Game)
                    item {
                        if (isMatchGame) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = strings.matchInstruction,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = currentPrompt.kind.primarySkill.localizedName(lang),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (kind.isTimed) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Outlined.Timer, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = if (remainingSeconds > 0) "${remainingSeconds}s" else extra.takeYourTime,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        text = locPrompt.instruction,
                                        style = MaterialTheme.typography.titleLarge,
                                        textAlign = TextAlign.Center,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    if (currentPrompt.promptGlyph != null) {
                                        Spacer(Modifier.height(14.dp))
                                        Text(
                                            text = currentPrompt.promptGlyph,
                                            fontFamily = TifinaghFontFamily,
                                            fontSize = 74.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    if (currentPrompt.promptAudioText != null) {
                                        Spacer(Modifier.height(12.dp))
                                        val audioId = "ex_${currentPrompt.id}"
                                        val playing = isPlayingAudioId == audioId
                                        Button(
                                            onClick = { onPlayAudio(audioId, currentPrompt.promptAudioText, defaultSlowAudio) },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.testTag("exercise_audio_button")
                                        ) {
                                            Icon(
                                                if (playing) Icons.Outlined.GraphicEq else Icons.AutoMirrored.Outlined.VolumeUp,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (playing) extra.playingCue else extra.listenToClue)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Activity-specific interactive board
                    item {
                        when (currentPrompt.kind) {
                            ExerciseKind.MATCH_PAIRS -> MatchPairsBoard(
                                prompt = currentPrompt,
                                onPlaySound = { item ->
                                    onPlayAudio("match_${item.id}", item.spokenCue, defaultSlowAudio)
                                },
                                onPairMatched = { correctCount++ },
                                onComplete = { errors ->
                                    val ok = errors <= 1
                                    stepCompleted = true
                                    stepWasCorrect = ok
                                    onRecordAttempt(
                                        currentPrompt.targetItem.id,
                                        SkillType.VISUAL_RECOGNITION,
                                        ExerciseKind.MATCH_PAIRS,
                                        ok,
                                        System.currentTimeMillis() - startTimeMs,
                                        null
                                    )
                                }
                            )

                            ExerciseKind.MEMORY_MATCH -> MemoryMatchBoard(
                                prompt = currentPrompt,
                                onComplete = { moves ->
                                    val ok = moves <= 8
                                    stepCompleted = true
                                    stepWasCorrect = true
                                    correctCount++
                                    onRecordAttempt(
                                        currentPrompt.targetItem.id,
                                        SkillType.ACTIVE_RECALL,
                                        ExerciseKind.MEMORY_MATCH,
                                        ok,
                                        System.currentTimeMillis() - startTimeMs,
                                        null
                                    )
                                }
                            )

                            ExerciseKind.BUILD_A_WORD -> BuildWordBoard(
                                prompt = currentPrompt,
                                completed = stepCompleted,
                                onSubmit = { assembled ->
                                    val ok = assembled == currentPrompt.correctOptionId
                                    stepCompleted = true
                                    stepWasCorrect = ok
                                    if (ok) correctCount++
                                    onRecordAttempt(
                                        currentPrompt.targetItem.id,
                                        SkillType.WORD_READING,
                                        ExerciseKind.BUILD_A_WORD,
                                        ok,
                                        System.currentTimeMillis() - startTimeMs,
                                        null
                                    )
                                }
                            )

                            ExerciseKind.WRITE_FROM_MEMORY -> HandwritingPracticePanel(
                                glyph = currentPrompt.targetItem.glyph,
                                letterName = currentPrompt.targetItem.name,
                                strokes = currentPrompt.targetItem.strokes,
                                initialStage = WritingStage.RECALL,
                                reducedMotion = reducedMotion,
                                onPracticeCompleted = {
                                    stepCompleted = true
                                    stepWasCorrect = true
                                    correctCount++
                                    onMarkWritingDone(currentPrompt.targetItem.id, ConfidenceLevel.OK)
                                }
                            )

                            else -> {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    val rows = currentPrompt.options.chunked(2)
                                    rows.forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowItems.forEach { option ->
                                                val isPicked = selectedOptionId == option.id
                                                val isCorrect = option.id == currentPrompt.correctOptionId
                                                val bgColor = when {
                                                    selectedOptionId == null -> MaterialTheme.colorScheme.surfaceContainerLowest
                                                    isPicked && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                                    isPicked && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                                    isCorrect -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                                                }
                                                val borderCol = when {
                                                    selectedOptionId == null -> MaterialTheme.colorScheme.outlineVariant
                                                    isPicked && isCorrect -> MaterialTheme.colorScheme.tertiary
                                                    isPicked && !isCorrect -> MaterialTheme.colorScheme.error
                                                    isCorrect -> MaterialTheme.colorScheme.tertiary
                                                    else -> MaterialTheme.colorScheme.outlineVariant
                                                }

                                                Surface(
                                                    shape = RoundedCornerShape(18.dp),
                                                    color = bgColor,
                                                    border = BorderStroke(1.5.dp, borderCol),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(18.dp))
                                                        .clickable(enabled = selectedOptionId == null) {
                                                            selectedOptionId = option.id
                                                            val ok = option.id == currentPrompt.correctOptionId
                                                            stepCompleted = true
                                                            stepWasCorrect = ok
                                                            if (ok) correctCount++
                                                            onRecordAttempt(
                                                                currentPrompt.targetItem.id,
                                                                currentPrompt.kind.primarySkill,
                                                                currentPrompt.kind,
                                                                ok,
                                                                System.currentTimeMillis() - startTimeMs,
                                                                null
                                                            )
                                                        }
                                                        .testTag("option_${option.id}")
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(vertical = 22.dp, horizontal = 10.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        if (option.isTifinagh) {
                                                            Text(
                                                                text = option.label,
                                                                fontFamily = TifinaghFontFamily,
                                                                fontSize = 42.sp,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        } else {
                                                            Text(
                                                                text = option.label,
                                                                style = MaterialTheme.typography.titleLarge,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                        }
                                                        if (option.secondaryLabel != null) {
                                                            Spacer(Modifier.height(2.dp))
                                                            Text(
                                                                text = option.secondaryLabel,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Emerald "Excellent!" feedback banner + full-width Royal Blue pill Next button (Panel 4)
                    if (stepCompleted) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (stepWasCorrect) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (stepWasCorrect) {
                                            SuccessCheckBadge(size = 28.dp)
                                        } else {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f, fill = false)) {
                                            Text(
                                                text = if (stepWasCorrect) strings.excellentLabel else strings.almostLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (stepWasCorrect) {
                                                    MaterialTheme.colorScheme.onTertiaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onErrorContainer
                                                }
                                            )
                                            if (!isMatchGame) {
                                                Text(
                                                    text = locPrompt.explanation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (currentIndex + 1 < prompts.size) {
                                            currentIndex++
                                        } else {
                                            finished = true
                                        }
                                    },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("exercise_next_button")
                                ) {
                                    Text(
                                        text = if (currentIndex + 1 < prompts.size) strings.nextLabel else strings.finishLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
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

/**
 * Interactive Match Game board modeled directly after Panel 4:
 * Bold Royal Blue Tifinagh tiles on the left, speaker + /sound/ tiles on the right,
 * live curved Royal Blue Bézier connector lines with green checkmark badges on matched pairs.
 */
@Composable
private fun MatchPairsBoard(
    prompt: ExercisePrompt,
    onPlaySound: (com.example.domain.model.LearningItem) -> Unit,
    onPairMatched: () -> Unit,
    onComplete: (errors: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    val leftItems = remember(prompt.id) { prompt.pairItems.shuffled() }
    val rightItems = remember(prompt.id) { prompt.pairItems.shuffled() }
    val matchedIds = remember(prompt.id) { mutableStateListOf<String>() }
    var selectedLeft by remember(prompt.id) { mutableStateOf<String?>(null) }
    var errors by remember(prompt.id) { mutableIntStateOf(0) }
    var mismatchHint by remember(prompt.id) { mutableStateOf(false) }

    val leftAnchors = remember(prompt.id) { mutableStateMapOf<String, Offset>() }
    val rightAnchors = remember(prompt.id) { mutableStateMapOf<String, Offset>() }
    var boardOrigin by remember { mutableStateOf(Offset.Zero) }
    val lineColor = MaterialTheme.colorScheme.primary

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (mismatchHint) {
            Text(
                strings.matchMismatchHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Force LTR geometry inside the match board so Tifinagh -> /IPA/ Bézier connectors always anchor on facing edges
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    boardOrigin = coords.positionInRoot()
                }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(42.dp)
            ) {
                // Left column: Tifinagh glyphs
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    leftItems.forEach { item ->
                        val matched = item.id in matchedIds
                        val selected = selectedLeft == item.id
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                matched -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                selected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.2.dp,
                                color = when {
                                    selected || matched -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(82.dp)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot() - boardOrigin
                                    leftAnchors[item.id] = Offset(
                                        x = pos.x + coords.size.width * 0.85f,
                                        y = pos.y + coords.size.height / 2f
                                    )
                                }
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !matched) {
                                    selectedLeft = item.id
                                    mismatchHint = false
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = item.glyph,
                                    fontFamily = TifinaghFontFamily,
                                    fontSize = 38.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Right column: Speaker + /IPA/ sound cards
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    rightItems.forEach { item ->
                        val matched = item.id in matchedIds
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (matched) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            border = BorderStroke(
                                width = 1.2.dp,
                                color = if (matched) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(82.dp)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInRoot() - boardOrigin
                                    rightAnchors[item.id] = Offset(
                                        x = pos.x + coords.size.width * 0.08f,
                                        y = pos.y + coords.size.height / 2f
                                    )
                                }
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !matched) {
                                    onPlaySound(item)
                                    val left = selectedLeft
                                    if (left != null) {
                                        if (left == item.id) {
                                            matchedIds.add(item.id)
                                            selectedLeft = null
                                            mismatchHint = false
                                            onPairMatched()
                                            if (matchedIds.size == prompt.pairItems.size) {
                                                onComplete(errors)
                                            }
                                        } else {
                                            errors++
                                            mismatchHint = true
                                        }
                                    }
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                                        contentDescription = "Hear ${item.ipa}",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = item.ipa,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (matched) {
                                    SuccessCheckBadge(
                                        size = 24.dp,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Curved Royal Blue Bézier connector overlay for matched pairs
            Canvas(modifier = Modifier.matchParentSize()) {
                matchedIds.forEach { id ->
                    val start = leftAnchors[id]
                    val end = rightAnchors[id]
                    if (start != null && end != null) {
                        val midX = (start.x + end.x) / 2f
                        val path = Path().apply {
                            moveTo(start.x, start.y)
                            cubicTo(
                                midX, start.y + 18.dp.toPx(),
                                midX, end.y - 18.dp.toPx(),
                                end.x, end.y
                            )
                        }
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }
        }
    }
}

private data class MemoryCard(
    val uid: String,
    val pairId: String,
    val display: String,
    val isTifinagh: Boolean
)

@Composable
private fun MemoryMatchBoard(
    prompt: ExercisePrompt,
    onComplete: (moves: Int) -> Unit
) {
    val cards = remember(prompt.id) {
        prompt.pairItems.flatMap { item ->
            listOf(
                MemoryCard("g_${item.id}", item.id, item.glyph, true),
                MemoryCard("s_${item.id}", item.id, "${item.name}\n${item.ipa}", false)
            )
        }.shuffled()
    }
    val matchedPairs = remember(prompt.id) { mutableStateListOf<String>() }
    val flipped = remember(prompt.id) { mutableStateListOf<String>() }
    var moves by remember(prompt.id) { mutableIntStateOf(0) }

    LaunchedEffect(flipped.size) {
        if (flipped.size == 2) {
            moves++
            val a = cards.first { it.uid == flipped[0] }
            val b = cards.first { it.uid == flipped[1] }
            delay(550L)
            if (a.pairId == b.pairId) {
                matchedPairs.add(a.pairId)
                if (matchedPairs.size == prompt.pairItems.size) onComplete(moves)
            }
            flipped.clear()
        }
    }

    val extra = extraCopyFor(LocalAppLanguage.current)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "${extra.pairsFound}: ${matchedPairs.size}/${prompt.pairItems.size}  •  ${extra.moves}: $moves",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        cards.chunked(4).forEach { rowCards ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowCards.forEach { card ->
                    val revealed = card.uid in flipped || card.pairId in matchedPairs
                    val matched = card.pairId in matchedPairs
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            matched -> MaterialTheme.colorScheme.tertiaryContainer
                            revealed -> MaterialTheme.colorScheme.surfaceContainerLowest
                            else -> MaterialTheme.colorScheme.primary
                        },
                        border = BorderStroke(
                            1.dp,
                            if (matched) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.95f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !revealed && flipped.size < 2) {
                                flipped.add(card.uid)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
                            if (revealed) {
                                if (card.isTifinagh) {
                                    Text(
                                        card.display,
                                        fontFamily = TifinaghFontFamily,
                                        fontSize = 28.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        card.display,
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                Text(
                                    "◇",
                                    fontSize = 22.sp,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuildWordBoard(
    prompt: ExercisePrompt,
    completed: Boolean,
    onSubmit: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val extra = extraCopyFor(LocalAppLanguage.current)
    val selectedIndices = remember(prompt.id) { mutableStateListOf<Int>() }
    val assembled = selectedIndices.joinToString("") { prompt.scrambledGlyphs.getOrElse(it) { "" } }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, PeriwinkleBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = assembled.ifEmpty { extra.tapLettersBelow },
                    fontFamily = if (assembled.isEmpty()) null else TifinaghFontFamily,
                    fontSize = if (assembled.isEmpty()) 15.sp else 32.sp,
                    color = if (assembled.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            prompt.scrambledGlyphs.forEachIndexed { idx, glyph ->
                val used = idx in selectedIndices
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (used) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(width = 60.dp, height = 58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !used && !completed) { selectedIndices.add(idx) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = glyph,
                            fontFamily = TifinaghFontFamily,
                            fontSize = 28.sp,
                            color = if (used) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (!completed) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { selectedIndices.clear() },
                    enabled = selectedIndices.isNotEmpty(),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(strings.clearLabel)
                }
                Button(
                    onClick = { onSubmit(assembled) },
                    enabled = assembled.isNotEmpty(),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(extra.checkWord)
                }
            }
        }
    }
}

@Composable
private fun SessionSummaryView(
    title: String,
    correct: Int,
    total: Int,
    onRetry: () -> Unit,
    onDone: () -> Unit
) {
    val strings = LocalAppStrings.current
    val extra = extraCopyFor(LocalAppLanguage.current)
    val ratio = if (total == 0) 0f else correct.toFloat() / total
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 500.dp)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ProgressRing(
            progress = ratio.coerceIn(0f, 1f),
            size = 116.dp,
            strokeWidth = 12.dp,
            trackColor = TealTrack,
            indicatorColor = MaterialTheme.colorScheme.secondary
        ) {
            Text(
                text = "$correct/$total",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = when {
                ratio >= 0.85f -> strings.excellentLabel
                ratio >= 0.6f -> extra.solidProgress
                else -> extra.goodWarmUp
            },
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = extra.sessionDoneBody(title),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(extra.practiceAnotherRound)
        }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onDone,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(extra.back)
        }
    }
}
