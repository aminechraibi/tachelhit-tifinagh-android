package com.example.ui.screens.syllables

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.SyllableActivityKind
import com.example.domain.model.SyllableItem
import com.example.domain.model.SyllablePrompt
import com.example.ui.components.AudioControlBar
import com.example.ui.components.SubtleTag
import com.example.ui.components.TachelhitHeaderBar
import com.example.ui.components.VoicePracticeCard
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.syllableCopyFor
import com.example.ui.theme.PeriwinkleBorder
import com.example.ui.theme.TealTrack
import com.example.ui.theme.TifinaghFontFamily
import kotlinx.coroutines.delay

/**
 * Reusable runner for all 6 syllable formation activities:
 * A. Discover, B. Listen & Identify, C. Read Aloud,
 * D. Build a Syllable, E. Memory Challenge, F. Quick Challenge.
 */
@Composable
fun SyllableActivityScreen(
    kind: SyllableActivityKind,
    prompts: List<SyllablePrompt>,
    isPlayingAudioId: String?,
    isRecordingVoice: Boolean,
    isPlayingRecording: Boolean,
    hasRecording: (String) -> Boolean,
    defaultSlowAudio: Boolean,
    showLatinAid: Boolean,
    showIpa: Boolean,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onPlayAudio: (assetId: String, cueText: String, slow: Boolean?) -> Unit,
    onStopAudio: () -> Unit,
    onStartRecord: (String) -> Unit,
    onStopRecord: () -> Unit,
    onPlayCompare: (String, String) -> Unit,
    onDeleteRecording: (String) -> Unit,
    onMarkSeen: (String) -> Unit,
    onRecordAttempt: (syllableId: String, kind: SyllableActivityKind, isCorrect: Boolean, elapsedMs: Long) -> Unit,
    onRetry: () -> Unit
) {
    BackHandler(onBack = onBack)

    val copy = syllableCopyFor(LocalAppLanguage.current)
    val meta = copy.activityMeta(kind)

    var index by remember(prompts) { mutableIntStateOf(0) }
    var score by remember(prompts) { mutableIntStateOf(0) }
    var finished by remember(prompts) { mutableStateOf(false) }
    var selectedOptionId by remember(index, prompts) { mutableStateOf<String?>(null) }
    var answered by remember(index, prompts) { mutableStateOf(false) }
    var lastCorrect by remember(index, prompts) { mutableStateOf(false) }
    var promptStartedMs by remember(index, prompts) { mutableLongStateOf(System.currentTimeMillis()) }

    val total = prompts.size
    val currentPrompt = prompts.getOrNull(index)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TachelhitHeaderBar(
                title = "${kind.letterBadge}. ${meta.title}",
                leading = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("syl_act_back")) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = meta.title,
                            tint = Color.White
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
            if (prompts.isEmpty() || currentPrompt == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(copy.emptyActivityMsg, style = MaterialTheme.typography.bodyLarge)
                }
                return@Box
            }

            if (finished) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = copy.sessionCompleteTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = copy.sessionCompleteBody(score, total.coerceAtLeast(1)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("syl_act_retry")
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(copy.retryLabel)
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) {
                        Text(copy.finishLabel)
                    }
                }
                return@Box
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (kind != SyllableActivityKind.MEMORY_CHALLENGE) {
                    LinearProgressIndicator(
                        progress = { (index + 1).toFloat() / total.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = TealTrack
                    )
                }

                Text(
                    text = meta.instruction,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                when (kind) {
                    SyllableActivityKind.DISCOVER -> {
                        val s = currentPrompt.targetSyllable
                        var joined by remember(index, prompts) { mutableStateOf(reducedMotion) }
                        LaunchedEffect(index, prompts) {
                            onMarkSeen(s.id)
                            if (!reducedMotion) {
                                joined = false
                                delay(450L)
                                joined = true
                            }
                        }

                        DiscoverCard(
                            syllable = s,
                            joined = joined,
                            showLatinAid = showLatinAid,
                            showIpa = showIpa,
                            onReplayJoin = { joined = true }
                        )
                        AudioControlBar(
                            title = s.latinTransliteration,
                            transcriptCue = s.spokenCue,
                            isPlaying = isPlayingAudioId == s.id,
                            defaultSlow = defaultSlowAudio,
                            onPlay = { slow -> onPlayAudio(s.id, s.spokenCue, slow) },
                            onStop = onStopAudio,
                            captionNote = copy.referenceAudioNotice
                        )

                        Button(
                            onClick = {
                                score++
                                onRecordAttempt(s.id, kind, true, System.currentTimeMillis() - promptStartedMs)
                                if (index + 1 < total) index++ else finished = true
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("syl_next_btn")
                        ) {
                            Text(if (index + 1 < total) copy.nextLabel else copy.finishLabel)
                        }
                    }

                    SyllableActivityKind.READ_ALOUD -> {
                        val s = currentPrompt.targetSyllable
                        var aidVisible by remember(index, prompts) { mutableStateOf(currentPrompt.showAidInPrompt) }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, PeriwinkleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = s.tifinagh,
                                        fontFamily = TifinaghFontFamily,
                                        fontSize = 68.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                AnimatedVisibility(visible = aidVisible) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (showLatinAid) {
                                            SubtleTag(
                                                text = s.latinTransliteration,
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        if (showIpa) {
                                            SubtleTag(
                                                text = s.ipa,
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { aidVisible = !aidVisible },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(
                                        if (aidVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (aidVisible) copy.hideAidLabel else copy.revealAidLabel)
                                }
                            }
                        }

                        Text(
                            text = copy.readAloudHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        AudioControlBar(
                            title = s.latinTransliteration,
                            transcriptCue = s.spokenCue,
                            isPlaying = isPlayingAudioId == s.id,
                            defaultSlow = defaultSlowAudio,
                            onPlay = { slow -> onPlayAudio(s.id, s.spokenCue, slow) },
                            onStop = onStopAudio,
                            captionNote = copy.referenceAudioNotice
                        )

                        VoicePracticeCard(
                            itemName = "${s.tifinagh} (${s.latinTransliteration})",
                            isRecording = isRecordingVoice,
                            isPlayingRecording = isPlayingRecording,
                            hasRecording = hasRecording(s.id),
                            onStartRecord = { onStartRecord(s.id) },
                            onStopRecord = onStopRecord,
                            onPlayCompare = { onPlayCompare(s.id, s.spokenCue) },
                            onDeleteRecording = { onDeleteRecording(s.id) }
                        )

                        Button(
                            onClick = {
                                score++
                                onRecordAttempt(s.id, kind, true, System.currentTimeMillis() - promptStartedMs)
                                if (index + 1 < total) index++ else finished = true
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("syl_next_btn")
                        ) {
                            Text(if (index + 1 < total) copy.markPractisedBtn else copy.finishLabel)
                        }
                    }

                    SyllableActivityKind.LISTEN_IDENTIFY -> {
                        val s = currentPrompt.targetSyllable
                        Text(
                            text = copy.listenPrompt,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        AudioControlBar(
                            title = "?",
                            transcriptCue = s.spokenCue,
                            isPlaying = isPlayingAudioId == s.id,
                            defaultSlow = defaultSlowAudio,
                            onPlay = { slow -> onPlayAudio(s.id, s.spokenCue, slow) },
                            onStop = onStopAudio,
                            captionNote = copy.referenceAudioNotice
                        )
                        SyllableOptionGrid(
                            prompt = currentPrompt,
                            selectedOptionId = selectedOptionId,
                            answered = answered,
                            onSelect = { optId ->
                                if (!answered) {
                                    selectedOptionId = optId
                                    answered = true
                                    val correct = optId == currentPrompt.correctOptionId
                                    lastCorrect = correct
                                    if (correct) score++
                                    onRecordAttempt(s.id, kind, correct, System.currentTimeMillis() - promptStartedMs)
                                    onPlayAudio(s.id, s.spokenCue, null)
                                }
                            }
                        )
                        if (answered) {
                            FeedbackBanner(
                                isCorrect = lastCorrect,
                                message = if (lastCorrect) {
                                    copy.correctMsg(s.tifinagh, s.latinTransliteration)
                                } else {
                                    copy.tryAgainMsg("${s.tifinagh} (${s.latinTransliteration})")
                                }
                            )
                            Button(
                                onClick = { if (index + 1 < total) index++ else finished = true },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("syl_next_btn")
                            ) {
                                Text(if (index + 1 < total) copy.nextLabel else copy.finishLabel)
                            }
                        }
                    }

                    SyllableActivityKind.QUICK_CHALLENGE -> {
                        val s = currentPrompt.targetSyllable
                        var visible by remember(index, prompts) { mutableStateOf(true) }
                        LaunchedEffect(index, prompts) {
                            visible = true
                            delay(currentPrompt.flashDurationMillis)
                            visible = false
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, PeriwinkleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AnimatedContent(
                                    targetState = visible,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "quick_flash_syl"
                                ) { show ->
                                    if (show) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = copy.watchCarefully,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                Text(
                                                    text = s.tifinagh,
                                                    fontFamily = TifinaghFontFamily,
                                                    fontSize = 62.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = copy.whichSyllableWasShown,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!visible || answered) {
                            SyllableOptionGrid(
                                prompt = currentPrompt,
                                selectedOptionId = selectedOptionId,
                                answered = answered,
                                onSelect = { optId ->
                                    if (!answered) {
                                        selectedOptionId = optId
                                        answered = true
                                        visible = true
                                        val correct = optId == currentPrompt.correctOptionId
                                        lastCorrect = correct
                                        if (correct) score++
                                        onRecordAttempt(s.id, kind, correct, System.currentTimeMillis() - promptStartedMs)
                                        onPlayAudio(s.id, s.spokenCue, null)
                                    }
                                }
                            )
                        }

                        if (answered) {
                            FeedbackBanner(
                                isCorrect = lastCorrect,
                                message = if (lastCorrect) {
                                    copy.correctMsg(s.tifinagh, s.latinTransliteration)
                                } else {
                                    copy.tryAgainMsg("${s.tifinagh} (${s.latinTransliteration})")
                                }
                            )
                            Button(
                                onClick = { if (index + 1 < total) index++ else finished = true },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("syl_next_btn")
                            ) {
                                Text(if (index + 1 < total) copy.nextLabel else copy.finishLabel)
                            }
                        }
                    }

                    SyllableActivityKind.BUILD_SYLLABLE -> {
                        val s = currentPrompt.targetSyllable
                        var pickedC by remember(index, prompts) { mutableStateOf<String?>(null) }
                        var pickedV by remember(index, prompts) { mutableStateOf<String?>(null) }
                        val cObj = currentPrompt.consonantChoices.firstOrNull { it.letterId == pickedC }
                        val vObj = currentPrompt.vowelChoices.firstOrNull { it.letterId == pickedV }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, PeriwinkleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = copy.buildTargetPrompt(s.latinTransliteration, s.ipa),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(10.dp))
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        SlotTile(cObj?.glyph ?: "?", MaterialTheme.colorScheme.primary)
                                        Text("+", style = MaterialTheme.typography.titleLarge)
                                        SlotTile(vObj?.glyph ?: "?", MaterialTheme.colorScheme.secondary)
                                        Text("=", style = MaterialTheme.typography.titleLarge)
                                        SlotTile(
                                            if (cObj != null && vObj != null) cObj.glyph + vObj.glyph else "—",
                                            MaterialTheme.colorScheme.primary,
                                            wide = true
                                        )
                                    }
                                }
                            }
                        }

                        AudioControlBar(
                            title = s.latinTransliteration,
                            transcriptCue = s.spokenCue,
                            isPlaying = isPlayingAudioId == s.id,
                            defaultSlow = defaultSlowAudio,
                            onPlay = { slow -> onPlayAudio(s.id, s.spokenCue, slow) },
                            onStop = onStopAudio,
                            captionNote = copy.referenceAudioNotice
                        )

                        Text(copy.selectConsonantLabel, style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            currentPrompt.consonantChoices.forEach { c ->
                                val selected = c.letterId == pickedC
                                Surface(
                                    onClick = { if (!answered) pickedC = c.letterId },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = c.glyph,
                                            fontFamily = TifinaghFontFamily,
                                            fontSize = 26.sp,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        Text(copy.selectVowelLabel, style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            currentPrompt.vowelChoices.forEach { v ->
                                val selected = v.letterId == pickedV
                                Surface(
                                    onClick = { if (!answered) pickedV = v.letterId },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(60.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = v.glyph,
                                            fontFamily = TifinaghFontFamily,
                                            fontSize = 26.sp,
                                            color = if (selected) Color.White else MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }

                        if (!answered) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { pickedC = null; pickedV = null },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.height(48.dp)
                                ) { Text(copy.clearBtn) }
                                Button(
                                    enabled = pickedC != null && pickedV != null,
                                    onClick = {
                                        val correct = pickedC == s.consonantId && pickedV == s.vowelId
                                        answered = true
                                        lastCorrect = correct
                                        if (correct) score++
                                        onRecordAttempt(s.id, kind, correct, System.currentTimeMillis() - promptStartedMs)
                                        onPlayAudio(s.id, s.spokenCue, null)
                                    },
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("syl_build_check")
                                ) { Text(copy.checkCombinationBtn) }
                            }
                        } else {
                            FeedbackBanner(
                                isCorrect = lastCorrect,
                                message = if (lastCorrect) {
                                    copy.correctMsg(s.tifinagh, s.latinTransliteration)
                                } else {
                                    copy.tryAgainMsg("${s.tifinagh} (${s.latinTransliteration})")
                                }
                            )
                            Button(
                                onClick = { if (index + 1 < total) index++ else finished = true },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("syl_next_btn")
                            ) {
                                Text(if (index + 1 < total) copy.nextLabel else copy.finishLabel)
                            }
                        }
                    }

                    SyllableActivityKind.MEMORY_CHALLENGE -> {
                        SyllableMemoryBoard(
                            items = currentPrompt.pairSyllables,
                            pairsLabel = copy.memoryPairsFound,
                            movesLabel = copy.memoryMoves,
                            onMatchAudio = { syl -> onPlayAudio(syl.id, syl.spokenCue, null) },
                            onComplete = { pairs ->
                                score = pairs
                                currentPrompt.pairSyllables.forEach { syl ->
                                    onRecordAttempt(syl.id, kind, true, System.currentTimeMillis() - promptStartedMs)
                                }
                                finished = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoverCard(
    syllable: SyllableItem,
    joined: Boolean,
    showLatinAid: Boolean,
    showIpa: Boolean,
    onReplayJoin: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, PeriwinkleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onReplayJoin() }
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                AnimatedContent(
                    targetState = joined,
                    transitionSpec = {
                        (fadeIn() + scaleIn(
                            initialScale = 0.78f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        )) togetherWith fadeOut()
                    },
                    label = "discover_join"
                ) { isMerged ->
                    if (isMerged) {
                        Text(
                            text = syllable.tifinagh,
                            fontFamily = TifinaghFontFamily,
                            fontSize = 72.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = syllable.consonantGlyph,
                                fontFamily = TifinaghFontFamily,
                                fontSize = 54.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = syllable.vowelGlyph,
                                fontFamily = TifinaghFontFamily,
                                fontSize = 54.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showLatinAid) {
                    SubtleTag(
                        text = syllable.latinTransliteration,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                }
                if (showIpa) {
                    SubtleTag(
                        text = syllable.ipa,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SyllableOptionGrid(
    prompt: SyllablePrompt,
    selectedOptionId: String?,
    answered: Boolean,
    onSelect: (String) -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            prompt.options.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { opt ->
                        val isCorrect = opt.id == prompt.correctOptionId
                        val isSelected = opt.id == selectedOptionId
                        val bg = when {
                            answered && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                            answered && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                            isSelected -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                        val border = when {
                            answered && isCorrect -> MaterialTheme.colorScheme.tertiary
                            answered && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Surface(
                            onClick = { onSelect(opt.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = bg,
                            border = BorderStroke(1.5.dp, border),
                            modifier = Modifier
                                .weight(1f)
                                .height(86.dp)
                                .testTag("syl_opt_${opt.id}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = opt.label,
                                    fontFamily = if (opt.isTifinagh) TifinaghFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
                                    fontSize = 36.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (opt.secondaryLabel != null) {
                                    Text(
                                        text = opt.secondaryLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun SlotTile(text: String, color: Color, wide: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = Modifier.size(width = if (wide) 82.dp else 56.dp, height = 60.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontFamily = TifinaghFontFamily,
                fontSize = 30.sp,
                color = color
            )
        }
    }
}

@Composable
private fun FeedbackBanner(isCorrect: Boolean, message: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isCorrect) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleSmall,
            color = if (isCorrect) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(14.dp),
            textAlign = TextAlign.Center
        )
    }
}

private data class MemoryCardData(
    val uid: String,
    val syllable: SyllableItem,
    val showTifinagh: Boolean
)

@Composable
private fun SyllableMemoryBoard(
    items: List<SyllableItem>,
    pairsLabel: String,
    movesLabel: String,
    onMatchAudio: (SyllableItem) -> Unit,
    onComplete: (Int) -> Unit
) {
    val cards = remember(items) {
        items.flatMap { s ->
            listOf(
                MemoryCardData("${s.id}_tif", s, showTifinagh = true),
                MemoryCardData("${s.id}_lat", s, showTifinagh = false)
            )
        }.shuffled()
    }
    var firstFlipped by remember(cards) { mutableStateOf<MemoryCardData?>(null) }
    var secondFlipped by remember(cards) { mutableStateOf<MemoryCardData?>(null) }
    val matchedIds = remember(cards) { mutableStateListOf<String>() }
    var moves by remember(cards) { mutableIntStateOf(0) }

    LaunchedEffect(firstFlipped, secondFlipped) {
        val a = firstFlipped
        val b = secondFlipped
        if (a != null && b != null) {
            moves++
            if (a.syllable.id == b.syllable.id) {
                matchedIds.add(a.syllable.id)
                onMatchAudio(a.syllable)
                firstFlipped = null
                secondFlipped = null
                if (matchedIds.size == items.size) {
                    delay(500L)
                    onComplete(items.size)
                }
            } else {
                delay(700L)
                firstFlipped = null
                secondFlipped = null
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SubtleTag(
            text = "$pairsLabel: ${matchedIds.size}/${items.size}",
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.tertiary
        )
        SubtleTag(
            text = "$movesLabel: $moves",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val cols = if (items.size >= 6) 3 else 2
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            cards.chunked(cols).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { card ->
                        val isMatched = card.syllable.id in matchedIds
                        val isFlipped = isMatched || card.uid == firstFlipped?.uid || card.uid == secondFlipped?.uid
                        Surface(
                            onClick = {
                                if (!isFlipped && secondFlipped == null) {
                                    if (firstFlipped == null) firstFlipped = card else secondFlipped = card
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isMatched -> MaterialTheme.colorScheme.tertiaryContainer
                                isFlipped -> MaterialTheme.colorScheme.surfaceContainerLowest
                                else -> MaterialTheme.colorScheme.primary
                            },
                            border = BorderStroke(
                                1.5.dp,
                                when {
                                    isMatched -> MaterialTheme.colorScheme.tertiary
                                    isFlipped -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(80.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isFlipped) {
                                    Text(
                                        text = if (card.showTifinagh) card.syllable.tifinagh else card.syllable.latinTransliteration,
                                        fontFamily = if (card.showTifinagh) TifinaghFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
                                        fontSize = if (card.showTifinagh) 30.sp else 22.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isMatched) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.White.copy(alpha = 0.35f))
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
