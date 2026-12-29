package com.example.ui.screens.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.engine.MasteryCalculator
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ExerciseKind
import com.example.domain.model.SkillType
import com.example.ui.components.AmazighDiamondDivider
import com.example.ui.components.AudioControlBar
import com.example.ui.components.HandwritingPracticePanel
import com.example.ui.components.InfoNoteBanner
import com.example.ui.components.MasteryBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.TachelhitHeaderBar
import com.example.ui.components.VoicePracticeCard
import com.example.ui.components.WritingStage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.extraCopyFor
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.i18n.localizedMeaning
import com.example.ui.i18n.localizedNote
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.TifinaghFontFamily
import com.example.ui.viewmodel.AppUiState

/**
 * Reusable 8-step Letter Lesson template styled cleanly after Panel 2:
 * Giant Royal Blue glyph -> Transliteration -> Periwinkle Name/Sound card ->
 * Play & Waveform bar -> Periwinkle Example word card -> Rich 8-step activities ->
 * Pinned < Previous / Next > pills.
 */
@Composable
fun LetterLessonScreen(
    letterId: String,
    uiState: AppUiState,
    isPlayingAudioId: String?,
    isRecordingVoice: Boolean,
    isPlayingRecording: Boolean,
    hasRecording: Boolean,
    onBack: () -> Unit,
    onNavigateLetter: (String) -> Unit,
    onMarkSeen: (String) -> Unit,
    onPlayAudio: (String, String, Boolean) -> Unit,
    onStopAudio: () -> Unit,
    onStartRecord: (String) -> Unit,
    onStopRecord: () -> Unit,
    onPlayCompare: (String, String) -> Unit,
    onDeleteRecording: (String) -> Unit,
    onWritingDone: (String, ConfidenceLevel?) -> Unit,
    onQuickCheckAttempt: (String, SkillType, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val extra = extraCopyFor(lang)
    val item = remember(letterId, uiState.letters) { uiState.letters.find { it.id == letterId } }
        ?: return
    val letterNote = remember(item.id, lang) { item.localizedNote(lang) }
    val idx = uiState.letters.indexOfFirst { it.id == letterId }
    val nextLetter = uiState.letters.getOrNull(idx + 1)
    val prevLetter = uiState.letters.getOrNull(idx - 1)
    val contrasts = remember(item, uiState.letters) {
        item.contrastIds.mapNotNull { cid -> uiState.letters.find { it.id == cid } }
    }
    val mastery = MasteryCalculator.calculate(uiState.progressMap[item.id])

    LaunchedEffect(letterId) {
        onMarkSeen(letterId)
    }

    var writingSaved by remember(letterId) { mutableStateOf(false) }
    var quickCheckAnswer by remember(letterId) { mutableStateOf<String?>(null) }

    val quickOptions = remember(letterId, uiState.letters) {
        val distractors = uiState.letters
            .filter { it.id != item.id && it.ipa != item.ipa }
            .take(3)
        (listOf(item) + distractors).sortedBy { it.name }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        topBar = {
            TachelhitHeaderBar(
                title = strings.alphabetTitle,
                subtitle = "${strings.letterLabel} ${item.order} ${strings.ofLabel} ${uiState.letters.size}",
                leading = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("lesson_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.previousLabel,
                            tint = Color.White
                        )
                    }
                },
                trailing = {
                    IconButton(
                        onClick = { onPlayAudio(item.id, item.spokenCue, uiState.settings.defaultSlowAudio) },
                        modifier = Modifier.testTag("lesson_header_audio_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.VolumeUp,
                            contentDescription = item.name,
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilledTonalButton(
                        onClick = { prevLetter?.let { onNavigateLetter(it.id) } },
                        enabled = prevLetter != null,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.previousLabel)
                    }

                    Button(
                        onClick = {
                            if (nextLetter != null) onNavigateLetter(nextLetter.id) else onBack()
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1.05f)
                            .height(48.dp)
                            .testTag("lesson_next_button")
                    ) {
                        Text(if (nextLetter != null) strings.nextLabel else strings.finishLabel, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. SEE — Clean giant Royal Blue glyph + bold transliteration (Panel 2)
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${extra.batchLabel} ${item.batchId} • ${item.category.localizedDisplayName(lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            MasteryBadge(state = mastery, compact = true)
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            text = item.glyph,
                            fontFamily = TifinaghFontFamily,
                            fontSize = if (uiState.settings.largeGlyphs) 136.sp else 116.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = item.latinAid,
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(Modifier.height(14.dp))

                        // Soft periwinkle Name & Sound box (Panel 2)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${strings.nameLabel}  ") }
                                        append(item.name)
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (uiState.settings.showIpa) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("${strings.soundLabel}  ") }
                                            append(item.ipa)
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (uiState.settings.showArabicAid) {
                                    Text(
                                        text = item.arabicAid,
                                        fontFamily = ArabicFontFamily,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. HEAR — Big circular Play button + Royal Blue Waveform Bars (Panel 2)
                item {
                    AudioControlBar(
                        title = "${extra.hearTitlePrefix} «${item.name}» (${item.ipa})",
                        transcriptCue = item.spokenCue,
                        isPlaying = isPlayingAudioId == item.id,
                        defaultSlow = uiState.settings.defaultSlowAudio,
                        onPlay = { slow -> onPlayAudio(item.id, item.spokenCue, slow) },
                        onStop = onStopAudio
                    )
                }

                // 3. Example word soft periwinkle card (Panel 2 focal highlight)
                if (item.examples.isNotEmpty()) {
                    item {
                        val word = item.examples.first()
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    onPlayAudio("word_${word.id}", word.latinAid, uiState.settings.defaultSlowAudio)
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = strings.exampleWordLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = word.tifinagh,
                                            fontFamily = TifinaghFontFamily,
                                            fontSize = 30.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (uiState.settings.showLatinAid) {
                                            Text(
                                                text = "(${word.latinAid})",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "=  ${word.localizedMeaning(lang)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (uiState.settings.showArabicAid) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = word.arabicAid,
                                        fontFamily = ArabicFontFamily,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item { AmazighDiamondDivider() }

                // 4. TRACE & WRITE — Styled after Panel 3
                item {
                    SectionHeader(
                        title = strings.writeLetterTitle,
                        subtitle = strings.writeLetterSubtitle
                    )
                }
                item {
                    HandwritingPracticePanel(
                        glyph = item.glyph,
                        letterName = item.name,
                        strokes = item.strokes,
                        initialStage = WritingStage.TRACE,
                        reducedMotion = uiState.settings.reducedMotion,
                        onPracticeCompleted = {
                            onWritingDone(item.id, ConfidenceLevel.OK)
                            writingSaved = true
                        }
                    )
                    AnimatedVisibility(visible = writingSaved) {
                        Row(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                strings.writeSavedNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }

                item { AmazighDiamondDivider() }

                // 5. UNDERSTAND — Articulation & mouth cue
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Outlined.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = strings.mouthCueTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = letterNote.articulationTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = letterNote.articulationCue,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(10.dp))
                            InfoNoteBanner(
                                icon = Icons.Outlined.Lightbulb,
                                title = strings.memoryCueTitle,
                                body = letterNote.tip,
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // 6. SAY — Local voice practice & compare
                item {
                    VoicePracticeCard(
                        itemName = item.name,
                        isRecording = isRecordingVoice,
                        isPlayingRecording = isPlayingRecording,
                        hasRecording = hasRecording,
                        onStartRecord = { onStartRecord(item.id) },
                        onStopRecord = onStopRecord,
                        onPlayCompare = { onPlayCompare(item.id, item.spokenCue) },
                        onDeleteRecording = { onDeleteRecording(item.id) }
                    )
                }

                // Compare similar letters
                if (contrasts.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Outlined.CompareArrows,
                                    null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(strings.compareSimilarTitle, style = MaterialTheme.typography.titleMedium)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                contrasts.forEach { other ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.background,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onNavigateLetter(other.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = other.glyph,
                                                fontFamily = TifinaghFontFamily,
                                                fontSize = 30.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(other.name, style = MaterialTheme.typography.titleSmall)
                                                Text(other.ipa, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 7. Quick Recall Check
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(strings.quickRecallTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = extra.quickRecallQuestion(item.name, item.ipa),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickOptions.forEach { opt ->
                                    val picked = quickCheckAnswer == opt.id
                                    val isRight = opt.id == item.id
                                    val bg = when {
                                        quickCheckAnswer == null -> MaterialTheme.colorScheme.surfaceContainerLowest
                                        picked && isRight -> MaterialTheme.colorScheme.tertiaryContainer
                                        picked && !isRight -> MaterialTheme.colorScheme.errorContainer
                                        isRight -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                                        else -> MaterialTheme.colorScheme.surfaceContainerLowest
                                    }
                                    val borderCol = when {
                                        quickCheckAnswer == null -> MaterialTheme.colorScheme.outlineVariant
                                        picked && isRight -> MaterialTheme.colorScheme.tertiary
                                        picked && !isRight -> MaterialTheme.colorScheme.error
                                        isRight -> MaterialTheme.colorScheme.tertiary
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = bg,
                                        border = BorderStroke(1.5.dp, borderCol),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = quickCheckAnswer == null) {
                                                quickCheckAnswer = opt.id
                                                onQuickCheckAttempt(
                                                    item.id,
                                                    SkillType.ACTIVE_RECALL,
                                                    opt.id == item.id
                                                )
                                            }
                                            .testTag("quick_check_${opt.id}")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 14.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = opt.glyph,
                                                fontFamily = TifinaghFontFamily,
                                                fontSize = 30.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                            if (quickCheckAnswer != null) {
                                Spacer(Modifier.height(10.dp))
                                val correct = quickCheckAnswer == item.id
                                Text(
                                    text = if (correct) {
                                        "${strings.excellentLabel} ${item.glyph} = ${item.name} (${item.ipa})."
                                    } else {
                                        "${strings.almostLabel} ${item.glyph} (${item.name})."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = if (correct) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                // Remaining example words if more than 1
                if (item.examples.size > 1) {
                    item {
                        SectionHeader(title = extra.moreExampleWords)
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            item.examples.drop(1).forEach { word ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = word.tifinagh,
                                                fontFamily = TifinaghFontFamily,
                                                fontSize = 26.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            val aidRow = buildList {
                                                if (uiState.settings.showLatinAid) add("(${word.latinAid})")
                                                add("= ${word.localizedMeaning(lang)}")
                                            }.joinToString("  ")
                                            Text(
                                                text = aidRow,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        IconButton(onClick = { onPlayAudio("word_${word.id}", word.latinAid, uiState.settings.defaultSlowAudio) }) {
                                            Icon(
                                                Icons.AutoMirrored.Outlined.VolumeUp,
                                                contentDescription = word.latinAid,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}
