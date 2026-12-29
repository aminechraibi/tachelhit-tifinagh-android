package com.example.ui.screens.practice

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Hearing
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spellcheck
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.ui.components.TachelhitHeaderBar
import com.example.ui.theme.PeriwinkleBorder
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.ExerciseKind
import com.example.ui.components.AmazighDiamondDivider
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubtleTag
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.extraCopyFor
import com.example.ui.i18n.localized
import com.example.ui.i18n.localizedName
import com.example.ui.theme.OchreContainer
import com.example.ui.theme.OchreHighlight
import com.example.ui.viewmodel.AppUiState

@Composable
fun PracticeHubScreen(
    uiState: AppUiState,
    onBack: () -> Unit,
    onStartExercise: (ExerciseKind, Boolean) -> Unit,
    onOpenAssessment: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val lang = LocalAppLanguage.current
    val extra = extraCopyFor(lang)
    val dueCount = uiState.stats.dueReviewCount

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TachelhitHeaderBar(
                title = extra.ch1GamesTitle,
                leading = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("practice_hub_back")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = extra.back, tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = extra.ch1GamesSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Daily Mystery / Mixed Challenge Featured Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.5.dp, PeriwinkleBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onStartExercise(ExerciseKind.MIXED_CHALLENGE, dueCount > 0) }
                            .testTag("practice_daily_mystery")
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (dueCount > 0) "${extra.memoryRescue} • $dueCount" else extra.dailyMystery,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (dueCount > 0) extra.recoverDueTitle else extra.mixedChallengeTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = extra.mixedChallengeBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onStartExercise(ExerciseKind.MIXED_CHALLENGE, dueCount > 0) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("practice_start_mixed_btn")
                            ) {
                                Text(extra.startSession)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Chapter Assessment Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenAssessment)
                            .testTag("practice_assessment_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.FactCheck,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = extra.ch1ChallengeTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = extra.ch1ChallengeBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = extra.ch1ChallengeTitle,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                item { AmazighDiamondDivider() }

                item {
                    SectionHeader(
                        title = extra.activityCatalogue,
                        subtitle = extra.activityCatalogueSubtitle
                    )
                }

                val itemsList = ExerciseKind.entries.filter { it != ExerciseKind.MIXED_CHALLENGE }
                items(itemsList, key = { it.name }) { kind ->
                    val loc = kind.localized(lang)
                    val icon = iconFor(kind)
                    val accent = accentFor(kind)
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .clickable { onStartExercise(kind, false) }
                            .testTag("exercise_card_${kind.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(accent.copy(alpha = 0.13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = loc.funName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (kind.isTimed) {
                                        SubtleTag(
                                            text = extra.optionalTimer,
                                            containerColor = OchreContainer,
                                            contentColor = OchreHighlight
                                        )
                                    }
                                }
                                Text(
                                    text = "${loc.title}  •  ${kind.primarySkill.localizedName(lang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                Text(
                                    text = loc.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = loc.title,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

private fun iconFor(kind: ExerciseKind): ImageVector = when (kind) {
    ExerciseKind.FIND_THE_LETTER -> Icons.Outlined.Search
    ExerciseKind.HEAR_AND_CHOOSE -> Icons.Outlined.Hearing
    ExerciseKind.LETTER_TO_SOUND -> Icons.Outlined.GraphicEq
    ExerciseKind.MATCH_PAIRS -> Icons.Outlined.Extension
    ExerciseKind.ODD_ONE_OUT -> Icons.Outlined.Tune
    ExerciseKind.MISSING_LETTER -> Icons.Outlined.Spellcheck
    ExerciseKind.MEMORY_MATCH -> Icons.Outlined.GridOn
    ExerciseKind.LISTEN_DETECTIVE -> Icons.AutoMirrored.Outlined.CompareArrows
    ExerciseKind.BUILD_A_WORD -> Icons.Outlined.Spellcheck
    ExerciseKind.QUICK_FLASH -> Icons.Outlined.Timer
    ExerciseKind.WRITE_FROM_MEMORY -> Icons.Outlined.Draw
    ExerciseKind.MIXED_CHALLENGE -> Icons.Outlined.Psychology
}

@Composable
private fun accentFor(kind: ExerciseKind): Color = when (kind) {
    ExerciseKind.HEAR_AND_CHOOSE,
    ExerciseKind.LETTER_TO_SOUND,
    ExerciseKind.LISTEN_DETECTIVE -> MaterialTheme.colorScheme.primary

    ExerciseKind.WRITE_FROM_MEMORY,
    ExerciseKind.BUILD_A_WORD,
    ExerciseKind.MEMORY_MATCH -> MaterialTheme.colorScheme.tertiary

    else -> MaterialTheme.colorScheme.secondary
}
