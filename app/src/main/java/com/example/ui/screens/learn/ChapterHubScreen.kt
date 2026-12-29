package com.example.ui.screens.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.engine.MasteryCalculator
import com.example.domain.model.ChapterStatus
import com.example.domain.model.ExerciseKind
import com.example.domain.model.MasteryState
import com.example.ui.components.AmazighDiamondDivider
import com.example.ui.components.ProgressRing
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubtleTag
import com.example.ui.components.TachelhitHeaderBar
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.extraCopyFor
import com.example.ui.i18n.localized
import com.example.ui.i18n.localizedNextReason
import com.example.ui.theme.PeriwinkleBorder
import com.example.ui.theme.TealTrack
import com.example.ui.theme.TifinaghFontFamily
import com.example.ui.viewmodel.AppUiState
import kotlin.math.roundToInt

/**
 * Isolated Chapter 1 Workspace styled cleanly in the Royal Blue / Teal / Ice-White system.
 */
@Composable
fun ChapterHubScreen(
    chapterId: String,
    uiState: AppUiState,
    onBack: () -> Unit,
    onOpenIntro: () -> Unit,
    onOpenAlphabet: () -> Unit,
    onOpenLetter: (String) -> Unit,
    onOpenSyllables: () -> Unit,
    onOpenChapterPracticeHub: () -> Unit,
    onStartExercise: (ExerciseKind, Boolean) -> Unit,
    onOpenAssessment: () -> Unit
) {
    BackHandler(onBack = onBack)

    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    val extra = extraCopyFor(lang)
    val chapter = uiState.chapters.firstOrNull { it.id == chapterId }
        ?: uiState.chapters.firstOrNull { it.status == ChapterStatus.AVAILABLE }
    val stats = uiState.stats
    val nextLetter = stats.nextRecommendedLetter
    val letterMap = uiState.letters.associateBy { it.id }
    val progressPct = (stats.overallProgressFraction * 100f).roundToInt()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TachelhitHeaderBar(
                title = if (chapter != null) "${strings.chapterLabel} ${chapter.number}: ${strings.alphabetTitle}" else "${strings.chapterLabel} 1",
                leading = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chapter_hub_back")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.chaptersTitle,
                            tint = Color.White
                        )
                    }
                },
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.CloudDone,
                                contentDescription = strings.offlineLabel,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (uiState.settings.offlinePackDownloaded) strings.offlineLabel else strings.onlineLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Clean White Chapter Progress Hero Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProgressRing(
                                    progress = stats.overallProgressFraction,
                                    size = 86.dp,
                                    strokeWidth = 10.dp,
                                    trackColor = TealTrack,
                                    indicatorColor = MaterialTheme.colorScheme.secondary
                                ) {
                                    Text(
                                        text = "$progressPct%",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = extra.ircamScriptLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${stats.seenCount} / ${stats.totalLetters} ${strings.lettersCountSuffix}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = localizedNextReason(
                                            lang = lang,
                                            seenCount = stats.seenCount,
                                            dueCount = stats.dueReviewCount,
                                            nextLetter = nextLetter
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    if (!uiState.settings.introCompleted && stats.seenCount == 0) {
                                        onOpenIntro()
                                    } else if (nextLetter != null) {
                                        onOpenLetter(nextLetter.id)
                                    } else {
                                        onOpenAlphabet()
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("chapter_hub_continue_btn")
                            ) {
                                Text(
                                    text = if (!uiState.settings.introCompleted && stats.seenCount == 0) {
                                        strings.startMeetTifinagh
                                    } else if (nextLetter != null) {
                                        "${strings.continueWithPrefix} ${nextLetter.glyph} (${nextLetter.name})"
                                    } else {
                                        strings.alphabetTitle
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Review Due banner inside Chapter 1
                if (stats.dueReviewCount > 0) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, PeriwinkleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onStartExercise(ExerciseKind.MIXED_CHALLENGE, true) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Schedule, null, tint = Color.White)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${stats.dueReviewCount} ${strings.dueForReviewSuffix}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        strings.insideChapterSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                // Inside Chapter 1 — 10 organized sections
                if (chapter != null) {
                    item {
                        SectionHeader(
                            title = "${strings.insideChapterPrefix} ${chapter.number}",
                            subtitle = strings.insideChapterSubtitle
                        )
                    }
                    items(chapter.sections, key = { it.id }) { section ->
                        val locSection = section.localized(lang)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    when (section.routeKey) {
                                        "meet_tifinagh" -> onOpenIntro()
                                        "alphabet_grid" -> onOpenAlphabet()
                                        "lesson_batch" -> onOpenLetter(nextLetter?.id ?: "tif_ya")
                                        "practice_hear" -> onStartExercise(ExerciseKind.HEAR_AND_CHOOSE, false)
                                        "practice_write" -> onStartExercise(ExerciseKind.WRITE_FROM_MEMORY, false)
                                        "practice_contrast" -> onStartExercise(ExerciseKind.LISTEN_DETECTIVE, false)
                                        "practice_hub" -> onOpenChapterPracticeHub()
                                        "syllable_formation" -> onOpenSyllables()
                                        "practice_words" -> onStartExercise(ExerciseKind.BUILD_A_WORD, false)
                                        "practice_review" -> onStartExercise(ExerciseKind.MIXED_CHALLENGE, true)
                                        "assessment" -> onOpenAssessment()
                                    }
                                }
                                .testTag("ch1_section_${section.order}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (section.order == 1 && uiState.settings.introCompleted) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = extra.done,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${section.order}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = locSection.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = locSection.purpose,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                SubtleTag(
                                    text = locSection.interactionLabel,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                item { AmazighDiamondDivider() }

                // 7 Progressive Letter Batches
                item {
                    SectionHeader(
                        title = strings.letterBatchesTitle,
                        subtitle = strings.letterBatchesSubtitle
                    )
                }

                items(uiState.batches, key = { it.id }) { batch ->
                    val locBatch = batch.localized(lang)
                    val batchLetters = batch.letterIds.mapNotNull { letterMap[it] }
                    val seenInBatch = batchLetters.count {
                        val p = uiState.progressMap[it.id]
                        p != null && (p.seen || p.totalAttempts > 0)
                    }
                    val fraction = if (batchLetters.isEmpty()) 0f else seenInBatch.toFloat() / batchLetters.size

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${extra.batchLabel} ${batch.id} • ${locBatch.title}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = locBatch.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "$seenInBatch/${batchLetters.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { fraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = TealTrack
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                batchLetters.forEach { item ->
                                    val state = MasteryCalculator.calculate(uiState.progressMap[item.id])
                                    val bg = when (state) {
                                        MasteryState.MASTERED -> MaterialTheme.colorScheme.tertiaryContainer
                                        MasteryState.FAMILIAR, MasteryState.PRACTISING, MasteryState.REVIEW_DUE -> MaterialTheme.colorScheme.secondaryContainer
                                        MasteryState.LEARNING -> MaterialTheme.colorScheme.primaryContainer
                                        MasteryState.NEW -> MaterialTheme.colorScheme.surfaceContainerLow
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = bg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (state == MasteryState.MASTERED) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                                            else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onOpenLetter(item.id) }
                                            .testTag("batch_letter_${item.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = item.glyph,
                                                fontFamily = TifinaghFontFamily,
                                                fontSize = 24.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            if (uiState.settings.showLatinAid) {
                                                Text(
                                                    text = item.latinAid,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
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
