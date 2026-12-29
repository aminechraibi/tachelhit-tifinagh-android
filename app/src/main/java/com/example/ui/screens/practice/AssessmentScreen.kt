package com.example.ui.screens.practice

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import com.example.ui.components.TachelhitHeaderBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AssessmentResult
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ExerciseKind
import com.example.domain.model.ExercisePrompt
import com.example.domain.model.LearningItem
import com.example.domain.model.SkillSummary
import com.example.domain.model.SkillType
import com.example.ui.components.ProgressRing
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.extraCopyFor
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.localizedText
import com.example.ui.theme.TifinaghFontFamily
import kotlin.math.roundToInt

/**
 * Chapter 1 Assessment mode — reports results cleanly by skill without punishing hints.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssessmentScreen(
    prompts: List<ExercisePrompt>,
    allLetters: List<LearningItem>,
    isPlayingAudioId: String?,
    defaultSlowAudio: Boolean,
    onBack: () -> Unit,
    onOpenLetter: (String) -> Unit,
    onPlayAudio: (String, String, Boolean) -> Unit,
    onRecordAttempt: (String, SkillType, ExerciseKind, Boolean, Long, ConfidenceLevel?) -> Unit,
    onSaveAssessment: (AssessmentResult) -> Unit,
    onRetake: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current
    val extra = extraCopyFor(lang)

    var index by remember(prompts) { mutableIntStateOf(0) }
    var finished by remember(prompts) { mutableStateOf(false) }
    val answers = remember(prompts) { mutableStateListOf<Pair<ExercisePrompt, Boolean>>() }
    var selectedId by remember(index, prompts) { mutableStateOf<String?>(null) }

    val resultReport = remember(finished) {
        if (!finished) null
        else {
            val skills = SkillType.entries.mapNotNull { skill ->
                val list = answers.filter { it.first.kind.primarySkill == skill }
                if (list.isEmpty()) null
                else SkillSummary(skill, list.size, list.count { it.second })
            }
            val weakIds = answers.filter { !it.second }.map { it.first.targetItem.id }.distinct()
            AssessmentResult(
                timestamp = System.currentTimeMillis(),
                totalQuestions = answers.size,
                correctQuestions = answers.count { it.second },
                skillBreakdown = skills,
                weakLetterIds = weakIds
            )
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TachelhitHeaderBar(
                title = extra.ch1ChallengeTitle,
                leading = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("assessment_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = extra.back, tint = Color.White)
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
            if (finished && resultReport != null) {
                val ratio = if (resultReport.totalQuestions == 0) 0f
                else resultReport.correctQuestions.toFloat() / resultReport.totalQuestions
                val weakLetters = resultReport.weakLetterIds.mapNotNull { id -> allLetters.find { it.id == id } }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        ProgressRing(
                            progress = ratio,
                            size = 112.dp,
                            strokeWidth = 9.dp,
                            indicatorColor = MaterialTheme.colorScheme.tertiary
                        ) {
                            Text(
                                "${resultReport.correctQuestions}/${resultReport.totalQuestions}",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(extra.assessmentSummary, style = MaterialTheme.typography.displaySmall)
                            Text(
                                extra.assessmentSummaryBody,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                resultReport.skillBreakdown.forEach { s ->
                                    Column {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(s.skill.localizedName(lang), style = MaterialTheme.typography.labelLarge)
                                            Text(
                                                "${(s.accuracy * 100).roundToInt()}% (${s.correct}/${s.attempts})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { s.accuracy },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = if (s.accuracy >= 0.75f) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (weakLetters.isNotEmpty()) {
                        item {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(extra.lettersToRevisit, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    weakLetters.forEach { item ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { onOpenLetter(item.id) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(item.glyph, fontFamily = TifinaghFontFamily, fontSize = 22.sp)
                                                Spacer(Modifier.width(6.dp))
                                                Text(item.name, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onRetake,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) { Text(extra.takeFreshChallenge) }
                            OutlinedButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) { Text(extra.done) }
                        }
                    }
                }
            } else if (prompts.isNotEmpty()) {
                val prompt = prompts[index]
                val locPrompt = prompt.localizedText(lang)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "${extra.questionOf(index + 1, prompts.size)}  •  ${extra.assessmentMode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (index + 1).toFloat() / prompts.size },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    prompt.kind.primarySkill.localizedName(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    locPrompt.instruction,
                                    style = MaterialTheme.typography.titleLarge,
                                    textAlign = TextAlign.Center
                                )
                                if (prompt.promptGlyph != null) {
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        prompt.promptGlyph,
                                        fontFamily = TifinaghFontFamily,
                                        fontSize = 64.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (prompt.promptAudioText != null) {
                                    Spacer(Modifier.height(10.dp))
                                    val aid = "assess_${prompt.id}"
                                    val playing = isPlayingAudioId == aid
                                    FilledTonalButton(
                                        onClick = { onPlayAudio(aid, prompt.promptAudioText, defaultSlowAudio) }
                                    ) {
                                        Icon(
                                            if (playing) Icons.Outlined.GraphicEq else Icons.AutoMirrored.Outlined.VolumeUp,
                                            null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (playing) extra.playingShort else extra.playClue)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            prompt.options.chunked(2).forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    row.forEach { opt ->
                                        val picked = selectedId == opt.id
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (picked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                                            modifier = Modifier
                                                .weight(1f)
                                                .border(
                                                    width = if (picked) 2.dp else 1.dp,
                                                    color = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { selectedId = opt.id }
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 18.dp, horizontal = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                if (opt.isTifinagh) {
                                                    Text(opt.label, fontFamily = TifinaghFontFamily, fontSize = 38.sp)
                                                } else {
                                                    Text(opt.label, style = MaterialTheme.typography.titleLarge)
                                                }
                                                if (opt.secondaryLabel != null) {
                                                    Text(opt.secondaryLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                val chosen = selectedId ?: return@Button
                                val ok = chosen == prompt.correctOptionId
                                answers.add(prompt to ok)
                                onRecordAttempt(
                                    prompt.targetItem.id,
                                    prompt.kind.primarySkill,
                                    prompt.kind,
                                    ok,
                                    2500L,
                                    null
                                )
                                if (index + 1 < prompts.size) {
                                    index++
                                } else {
                                    val skills = SkillType.entries.mapNotNull { skill ->
                                        val list = answers.filter { it.first.kind.primarySkill == skill }
                                        if (list.isEmpty()) null
                                        else SkillSummary(skill, list.size, list.count { it.second })
                                    }
                                    val weakIds = answers.filter { !it.second }.map { it.first.targetItem.id }.distinct()
                                    onSaveAssessment(
                                        AssessmentResult(
                                            timestamp = System.currentTimeMillis(),
                                            totalQuestions = answers.size,
                                            correctQuestions = answers.count { it.second },
                                            skillBreakdown = skills,
                                            weakLetterIds = weakIds
                                        )
                                    )
                                    finished = true
                                }
                            },
                            enabled = selectedId != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("assessment_next_button")
                        ) {
                            Text(if (index + 1 < prompts.size) extra.submitAndNext else extra.finishAssessment)
                        }
                    }
                }
            }
        }
    }
}
