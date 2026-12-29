package com.example.ui.screens.syllables

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.SyllableActivityKind
import com.example.domain.model.SyllableConsonantSpec
import com.example.domain.model.SyllableDifficultyLevel
import com.example.domain.model.SyllableItem
import com.example.domain.model.SyllableSequence
import com.example.domain.model.SyllableValidationStatus
import com.example.domain.model.SyllableVowelSpec
import com.example.domain.model.SyllableWordBridge
import com.example.ui.components.AudioControlBar
import com.example.ui.components.ProgressRing
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubtleTag
import com.example.ui.components.TachelhitHeaderBar
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.localizedMeaning
import com.example.ui.i18n.syllableCopyFor
import com.example.ui.theme.PeriwinkleBorder
import com.example.ui.theme.TealTrack
import com.example.ui.theme.TifinaghFontFamily
import com.example.ui.viewmodel.AppUiState
import kotlin.math.roundToInt

/**
 * Reusable hub screen for « Formation des syllabes » (Syllable Formation).
 * Consumes structured repository lists so future chapters can reuse this screen directly.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SyllableFormationScreen(
    chapterId: String,
    uiState: AppUiState,
    consonants: List<SyllableConsonantSpec>,
    vowels: List<SyllableVowelSpec>,
    syllables: List<SyllableItem>,
    sequences: List<SyllableSequence>,
    wordBridges: List<SyllableWordBridge>,
    isPlayingAudioId: String?,
    onBack: () -> Unit,
    onPlayAudio: (assetId: String, cueText: String, slow: Boolean?) -> Unit,
    onStopAudio: () -> Unit,
    onMarkSyllableSeen: (String) -> Unit,
    onLaunchActivity: (SyllableActivityKind, SyllableDifficultyLevel) -> Unit
) {
    BackHandler(onBack = onBack)

    val lang = LocalAppLanguage.current
    val copy = syllableCopyFor(lang)
    val wordById = remember(uiState.exampleWords) { uiState.exampleWords.associateBy { it.id } }

    val fullVowels = remember(vowels) { vowels.filter { it.isFullCombiningVowel } }
    val schwaVowel = remember(vowels) { vowels.firstOrNull { !it.isFullCombiningVowel } }

    // Default to ⴱ (yab) + ⴰ (ya) -> ⴱⴰ as illustrated in the learning plan
    var selectedConsonantId by remember(consonants) {
        mutableStateOf(consonants.firstOrNull { it.letterId == "tif_yab" }?.letterId ?: consonants.firstOrNull()?.letterId.orEmpty())
    }
    var selectedVowelId by remember(fullVowels) {
        mutableStateOf(fullVowels.firstOrNull()?.letterId.orEmpty())
    }
    var selectedLevel by remember { mutableStateOf(SyllableDifficultyLevel.LEVEL_2_COMBINE_ONE) }

    val selectedConsonant = consonants.firstOrNull { it.letterId == selectedConsonantId }
    val selectedVowel = vowels.firstOrNull { it.letterId == selectedVowelId }
    val combinedSyllable = remember(syllables, selectedConsonantId, selectedVowelId) {
        syllables.firstOrNull { it.consonantId == selectedConsonantId && it.vowelId == selectedVowelId }
    }
    val progressPct = (uiState.syllableProgress.progressFraction * 100f).roundToInt()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TachelhitHeaderBar(
                title = copy.screenTitle,
                leading = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("syllables_back")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = copy.screenTitle,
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero card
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
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ProgressRing(
                                    progress = uiState.syllableProgress.progressFraction,
                                    size = 82.dp,
                                    strokeWidth = 9.dp,
                                    trackColor = TealTrack,
                                    indicatorColor = MaterialTheme.colorScheme.secondary
                                ) {
                                    Text(
                                        text = "$progressPct%",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = copy.heroBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${uiState.syllableProgress.seenCount} / ${syllables.size} ${copy.heroProgressSuffix}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = copy.screenSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { onLaunchActivity(SyllableActivityKind.DISCOVER, selectedLevel) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("syllables_start_discover_btn")
                            ) {
                                Text(copy.startDiscoverBtn, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Interactive Syllable Lab
                item {
                    SectionHeader(title = copy.labTitle, subtitle = copy.labSubtitle)
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, PeriwinkleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Animated C + V -> CV Preview (always LTR so glyph order stays faithful)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 18.dp, horizontal = 14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = selectedConsonant?.glyph ?: "?",
                                                fontFamily = TifinaghFontFamily,
                                                fontSize = 34.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "+",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = selectedVowel?.glyph ?: "?",
                                                fontFamily = TifinaghFontFamily,
                                                fontSize = 34.sp,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                            Text(
                                                text = "→",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            AnimatedContent(
                                                targetState = combinedSyllable?.tifinagh ?: "—",
                                                transitionSpec = {
                                                    (fadeIn() + scaleIn(
                                                        initialScale = 0.8f,
                                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                                    )) togetherWith fadeOut()
                                                },
                                                label = "syllable_result"
                                            ) { glyph ->
                                                Surface(
                                                    shape = RoundedCornerShape(16.dp),
                                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                                                ) {
                                                    Text(
                                                        text = glyph,
                                                        fontFamily = TifinaghFontFamily,
                                                        fontSize = if (uiState.settings.largeGlyphs) 56.sp else 46.sp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))

                                        if (combinedSyllable != null) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (uiState.settings.showLatinAid) {
                                                    SubtleTag(
                                                        text = "${copy.orthographyLabel}: ${combinedSyllable.latinTransliteration}",
                                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                        contentColor = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                if (uiState.settings.showIpa) {
                                                    SubtleTag(
                                                        text = "${copy.pronunciationLabel}: ${combinedSyllable.ipa}",
                                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                        contentColor = MaterialTheme.colorScheme.secondary
                                                    )
                                                }
                                                if (uiState.settings.showArabicAid) {
                                                    SubtleTag(
                                                        text = combinedSyllable.arabicAid,
                                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                        contentColor = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            SubtleTag(
                                                text = if (combinedSyllable.validationStatus == SyllableValidationStatus.ATTESTED_IN_WORD) {
                                                    copy.attestedWordBadge
                                                } else {
                                                    copy.draftStatusBadge
                                                },
                                                containerColor = if (combinedSyllable.validationStatus == SyllableValidationStatus.ATTESTED_IN_WORD) {
                                                    MaterialTheme.colorScheme.tertiaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.secondaryContainer
                                                },
                                                contentColor = if (combinedSyllable.validationStatus == SyllableValidationStatus.ATTESTED_IN_WORD) {
                                                    MaterialTheme.colorScheme.tertiary
                                                } else {
                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                }
                                            )
                                        } else {
                                            Text(
                                                text = copy.unavailableCombinationNote,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // Consonant selector
                            Text(
                                text = copy.selectConsonantLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(end = 4.dp)
                            ) {
                                items(consonants, key = { it.letterId }) { c ->
                                    val selected = c.letterId == selectedConsonantId
                                    Surface(
                                        onClick = {
                                            selectedConsonantId = c.letterId
                                            if (selectedVowelId !in c.availableVowelIds) {
                                                selectedVowelId = c.availableVowelIds.firstOrNull().orEmpty()
                                            }
                                            syllables.firstOrNull {
                                                it.consonantId == c.letterId && it.vowelId == selectedVowelId
                                            }?.let { onMarkSyllableSeen(it.id) }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .size(width = 56.dp, height = 60.dp)
                                            .testTag("syl_consonant_${c.letterId}")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = c.glyph,
                                                fontFamily = TifinaghFontFamily,
                                                fontSize = 24.sp,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.primary
                                            )
                                            if (uiState.settings.showLatinAid) {
                                                Text(
                                                    text = c.latinAid,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))

                            // Vowel selector (only valid full vowels enabled per consonant)
                            Text(
                                text = copy.selectVowelLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                fullVowels.forEach { v ->
                                    val available = selectedConsonant?.availableVowelIds?.contains(v.letterId) == true
                                    val selected = v.letterId == selectedVowelId
                                    Surface(
                                        onClick = {
                                            if (available) {
                                                selectedVowelId = v.letterId
                                                syllables.firstOrNull {
                                                    it.consonantId == selectedConsonantId && it.vowelId == v.letterId
                                                }?.let { onMarkSyllableSeen(it.id) }
                                            }
                                        },
                                        enabled = available,
                                        shape = RoundedCornerShape(14.dp),
                                        color = when {
                                            selected && available -> MaterialTheme.colorScheme.secondary
                                            available -> MaterialTheme.colorScheme.surfaceContainerLow
                                            else -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected && available) MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(60.dp)
                                            .testTag("syl_vowel_${v.letterId}")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = v.glyph,
                                                fontFamily = TifinaghFontFamily,
                                                fontSize = 24.sp,
                                                color = when {
                                                    selected && available -> Color.White
                                                    available -> MaterialTheme.colorScheme.secondary
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                                }
                                            )
                                            Text(
                                                text = if (uiState.settings.showLatinAid) v.latinAid else v.ipa,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected && available) Color.White.copy(alpha = 0.9f)
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // Phonetic note if emphatic / labiovelar
                            when (combinedSyllable?.phoneticNoteKey ?: selectedConsonant?.phoneticNoteKey) {
                                "emphatic_a", "emphatic_i", "emphatic_u", "emphatic_coloring" -> {
                                    Spacer(Modifier.height(10.dp))
                                    SyllableInfoChip(text = copy.emphaticNote)
                                }
                                "labiovelar_no_u" -> {
                                    Spacer(Modifier.height(10.dp))
                                    SyllableInfoChip(text = copy.labiovelarNote)
                                }
                            }

                            // Audio control bar
                            if (combinedSyllable != null) {
                                Spacer(Modifier.height(12.dp))
                                AudioControlBar(
                                    title = combinedSyllable.latinTransliteration,
                                    transcriptCue = combinedSyllable.spokenCue,
                                    isPlaying = isPlayingAudioId == combinedSyllable.id,
                                    defaultSlow = uiState.settings.defaultSlowAudio,
                                    onPlay = { slow ->
                                        onMarkSyllableSeen(combinedSyllable.id)
                                        onPlayAudio(combinedSyllable.id, combinedSyllable.spokenCue, slow)
                                    },
                                    onStop = onStopAudio,
                                    captionNote = copy.referenceAudioNotice
                                )
                            }

                            if (schwaVowel != null) {
                                Spacer(Modifier.height(10.dp))
                                SyllableInfoChip(text = copy.schwaNote)
                            }
                        }
                    }
                }

                // Progressive levels selector (1–6)
                item {
                    SectionHeader(title = copy.levelsTitle, subtitle = copy.levelsSubtitle)
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(end = 4.dp)
                    ) {
                        items(SyllableDifficultyLevel.entries, key = { it.name }) { lvl ->
                            val isSelected = selectedLevel == lvl
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedLevel = lvl },
                                label = { Text("${copy.levelLabelPrefix} ${lvl.number}", maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("syl_level_${lvl.number}")
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${copy.levelLabelPrefix} ${selectedLevel.number} • ${copy.levelTitle(selectedLevel)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = copy.levelDesc(selectedLevel),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 6 Learning Activities (A–F)
                item {
                    SectionHeader(title = copy.activitiesTitle, subtitle = copy.activitiesSubtitle)
                }

                items(SyllableActivityKind.entries, key = { it.name }) { kind ->
                    val meta = copy.activityMeta(kind)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onLaunchActivity(kind, selectedLevel) }
                            .testTag("syl_activity_${kind.code}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = kind.letterBadge,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = meta.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = meta.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = meta.title,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Level 5: Syllable Sequences
                item {
                    SectionHeader(title = copy.sequencesTitle, subtitle = copy.sequencesSubtitle)
                }

                items(sequences, key = { it.id }) { seq ->
                    val linkedWord = seq.linkedWordId?.let { wordById[it] }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onPlayAudio(seq.id, seq.latinReading, null) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        seq.displayChunks.forEach { chunk ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = chunk,
                                                    fontFamily = TifinaghFontFamily,
                                                    fontSize = 22.sp,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (linkedWord != null) {
                                        "${seq.latinReading} (${linkedWord.localizedMeaning(lang)})"
                                    } else {
                                        seq.latinReading
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (linkedWord == null) {
                                SubtleTag(
                                    text = copy.drillOnlyTag,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            } else {
                                Icon(
                                    Icons.Outlined.Verified,
                                    contentDescription = copy.attestedWordBadge,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Level 6: Bridge to verified ExampleWords
                item {
                    SectionHeader(title = copy.wordBridgeTitle, subtitle = copy.wordBridgeSubtitle)
                }

                items(wordBridges, key = { it.id }) { wb ->
                    val word = wordById[wb.exampleWordId] ?: return@items
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onPlayAudio(wb.id, "${word.latinAid}, ${word.meaning}", null) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        wb.chunks.forEachIndexed { idx, chunk ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                                ) {
                                                    Text(
                                                        text = chunk,
                                                        fontFamily = TifinaghFontFamily,
                                                        fontSize = 22.sp,
                                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                                if (uiState.settings.showLatinAid) {
                                                    Text(
                                                        text = wb.chunkReadings[idx],
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = word.localizedMeaning(lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (uiState.settings.showLatinAid) {
                                        Text(
                                            text = word.latinAid,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Linguistic transparency note
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = copy.linguisticNoteTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = copy.linguisticNoteBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun SyllableInfoChip(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
