package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.ExerciseKind
import com.example.domain.model.SyllableActivityKind
import com.example.domain.model.SyllableDifficultyLevel
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.learn.AlphabetGridScreen
import com.example.ui.screens.learn.ChapterHubScreen
import com.example.ui.screens.learn.LearnScreen
import com.example.ui.screens.learn.LetterLessonScreen
import com.example.ui.screens.learn.MeetTifinaghScreen
import com.example.ui.screens.practice.AssessmentScreen
import com.example.ui.screens.practice.ExerciseSessionScreen
import com.example.ui.screens.practice.PracticeChaptersScreen
import com.example.ui.screens.practice.PracticeHubScreen
import com.example.ui.screens.progress.ProgressScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.syllables.SyllableActivityScreen
import com.example.ui.screens.syllables.SyllableFormationScreen
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.viewmodel.MainViewModel

enum class TopTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    LEARN("Chapters", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_learn"),
    PRACTICE("Games", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_practice"),
    PROGRESS("Progress", Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_progress"),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings");

    fun localizedLabel(strings: AppStrings): String = when (this) {
        HOME -> strings.tabHome
        LEARN -> strings.tabChapters
        PRACTICE -> strings.tabGames
        PROGRESS -> strings.tabProgress
        SETTINGS -> strings.tabSettings
    }
}

sealed interface AppDestination {
    data object Tabs : AppDestination
    data class ChapterHub(val chapterId: String) : AppDestination
    data class ChapterPracticeHub(val chapterId: String) : AppDestination
    data object MeetTifinagh : AppDestination
    data object AlphabetGrid : AppDestination
    data class LetterLesson(val letterId: String) : AppDestination
    data class SyllableFormation(val chapterId: String) : AppDestination
    data class SyllableActivity(
        val chapterId: String,
        val kind: SyllableActivityKind,
        val level: SyllableDifficultyLevel,
        val sessionSeed: Int
    ) : AppDestination
    data class ExerciseSession(val kind: ExerciseKind, val reviewOnly: Boolean, val sessionSeed: Int) : AppDestination
    data class Assessment(val sessionSeed: Int) : AppDestination
}

@Composable
fun TachelhitAppScaffold(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isPlayingAudioId by viewModel.isPlayingAudioId.collectAsStateWithLifecycle()
    val isRecordingVoice by viewModel.isRecordingVoice.collectAsStateWithLifecycle()
    val isPlayingRecording by viewModel.isPlayingRecording.collectAsStateWithLifecycle()
    val diagnosticLogs by viewModel.diagnosticLogs.collectAsStateWithLifecycle()
    val diagnosticSizeBytes by viewModel.diagnosticSizeBytes.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current

    var currentTab by remember { mutableStateOf(TopTab.HOME) }
    val backStack = remember { mutableStateListOf<AppDestination>(AppDestination.Tabs) }
    var sessionSeedCounter by remember { mutableIntStateOf(1) }

    val destination = backStack.lastOrNull() ?: AppDestination.Tabs

    fun push(dest: AppDestination) {
        viewModel.stopAudio()
        backStack.add(dest)
    }

    fun replaceTop(dest: AppDestination) {
        viewModel.stopAudio()
        if (backStack.size > 1) backStack[backStack.lastIndex] = dest else backStack.add(dest)
    }

    fun pop() {
        viewModel.stopAudio()
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }

    fun openExercise(kind: ExerciseKind, reviewOnly: Boolean = false) {
        sessionSeedCounter++
        push(AppDestination.ExerciseSession(kind, reviewOnly, sessionSeedCounter))
    }

    fun openAssessment() {
        sessionSeedCounter++
        push(AppDestination.Assessment(sessionSeedCounter))
    }

    when (val dest = destination) {
        is AppDestination.ChapterHub -> ChapterHubScreen(
            chapterId = dest.chapterId,
            uiState = uiState,
            onBack = ::pop,
            onOpenIntro = { push(AppDestination.MeetTifinagh) },
            onOpenAlphabet = { push(AppDestination.AlphabetGrid) },
            onOpenLetter = { id -> push(AppDestination.LetterLesson(id)) },
            onOpenSyllables = { push(AppDestination.SyllableFormation(dest.chapterId)) },
            onOpenChapterPracticeHub = { push(AppDestination.ChapterPracticeHub(dest.chapterId)) },
            onStartExercise = ::openExercise,
            onOpenAssessment = ::openAssessment
        )

        is AppDestination.SyllableFormation -> SyllableFormationScreen(
            chapterId = dest.chapterId,
            uiState = uiState,
            consonants = remember(dest.chapterId) { viewModel.getSyllableConsonants(dest.chapterId) },
            vowels = remember(dest.chapterId) { viewModel.getSyllableVowels(dest.chapterId) },
            syllables = remember(dest.chapterId) { viewModel.getSyllables(dest.chapterId) },
            sequences = remember(dest.chapterId) { viewModel.getSyllableSequences(dest.chapterId) },
            wordBridges = remember(dest.chapterId) { viewModel.getSyllableWordBridges(dest.chapterId) },
            isPlayingAudioId = isPlayingAudioId,
            onBack = ::pop,
            onPlayAudio = viewModel::playAudioCue,
            onStopAudio = viewModel::stopAudio,
            onMarkSyllableSeen = { sylId -> viewModel.markSyllableSeen(sylId, dest.chapterId) },
            onLaunchActivity = { kind, level ->
                sessionSeedCounter++
                push(AppDestination.SyllableActivity(dest.chapterId, kind, level, sessionSeedCounter))
            }
        )

        is AppDestination.SyllableActivity -> {
            val prompts = remember(dest.chapterId, dest.kind, dest.level, dest.sessionSeed) {
                viewModel.buildSyllableSession(dest.chapterId, dest.kind, dest.level, dest.sessionSeed)
            }
            SyllableActivityScreen(
                kind = dest.kind,
                prompts = prompts,
                isPlayingAudioId = isPlayingAudioId,
                isRecordingVoice = isRecordingVoice,
                isPlayingRecording = isPlayingRecording,
                hasRecording = viewModel::hasRecording,
                defaultSlowAudio = uiState.settings.defaultSlowAudio,
                showLatinAid = uiState.settings.showLatinAid,
                showIpa = uiState.settings.showIpa,
                reducedMotion = uiState.settings.reducedMotion,
                onBack = ::pop,
                onPlayAudio = viewModel::playAudioCue,
                onStopAudio = viewModel::stopAudio,
                onStartRecord = viewModel::startVoiceRecord,
                onStopRecord = viewModel::stopVoiceRecord,
                onPlayCompare = viewModel::playCompareVoice,
                onDeleteRecording = viewModel::deleteVoiceRecording,
                onMarkSeen = { sylId -> viewModel.markSyllableSeen(sylId, dest.chapterId) },
                onRecordAttempt = { sylId, kind, ok, elapsed ->
                    viewModel.recordSyllableAttempt(sylId, kind, ok, elapsed, dest.chapterId)
                },
                onRetry = {
                    sessionSeedCounter++
                    replaceTop(AppDestination.SyllableActivity(dest.chapterId, dest.kind, dest.level, sessionSeedCounter))
                }
            )
        }

        is AppDestination.ChapterPracticeHub -> PracticeHubScreen(
            uiState = uiState,
            onBack = ::pop,
            onStartExercise = ::openExercise,
            onOpenAssessment = ::openAssessment
        )

        AppDestination.MeetTifinagh -> MeetTifinaghScreen(
            onBack = {
                viewModel.setIntroCompleted(true)
                pop()
            },
            onStartFirstBatch = {
                viewModel.setIntroCompleted(true)
                replaceTop(AppDestination.LetterLesson("tif_ya"))
            }
        )

        AppDestination.AlphabetGrid -> AlphabetGridScreen(
            uiState = uiState,
            onBack = ::pop,
            onSelectLetter = { id -> push(AppDestination.LetterLesson(id)) }
        )

        is AppDestination.LetterLesson -> LetterLessonScreen(
            letterId = dest.letterId,
            uiState = uiState,
            isPlayingAudioId = isPlayingAudioId,
            isRecordingVoice = isRecordingVoice,
            isPlayingRecording = isPlayingRecording,
            hasRecording = viewModel.hasRecording(dest.letterId),
            onBack = ::pop,
            onNavigateLetter = { nextId -> replaceTop(AppDestination.LetterLesson(nextId)) },
            onMarkSeen = viewModel::markLetterSeen,
            onPlayAudio = viewModel::playAudioCue,
            onStopAudio = viewModel::stopAudio,
            onStartRecord = viewModel::startVoiceRecord,
            onStopRecord = viewModel::stopVoiceRecord,
            onPlayCompare = viewModel::playCompareVoice,
            onDeleteRecording = viewModel::deleteVoiceRecording,
            onWritingDone = viewModel::markWritingCompleted,
            onQuickCheckAttempt = { id, skill, correct ->
                viewModel.recordAttempt(id, skill, ExerciseKind.FIND_THE_LETTER, correct, 2000L, null)
            }
        )

        is AppDestination.ExerciseSession -> {
            val prompts = remember(dest.kind, dest.reviewOnly, dest.sessionSeed) {
                viewModel.buildExerciseSession(
                    kind = dest.kind,
                    reviewOnly = dest.reviewOnly,
                    count = if (dest.kind == ExerciseKind.MATCH_PAIRS || dest.kind == ExerciseKind.MEMORY_MATCH) 1 else 6
                )
            }
            ExerciseSessionScreen(
                kind = dest.kind,
                prompts = prompts,
                isPlayingAudioId = isPlayingAudioId,
                defaultSlowAudio = uiState.settings.defaultSlowAudio,
                reducedMotion = uiState.settings.reducedMotion,
                onBack = ::pop,
                onPlayAudio = viewModel::playAudioCue,
                onRecordAttempt = viewModel::recordAttempt,
                onMarkWritingDone = viewModel::markWritingCompleted,
                onRetry = {
                    sessionSeedCounter++
                    replaceTop(AppDestination.ExerciseSession(dest.kind, dest.reviewOnly, sessionSeedCounter))
                }
            )
        }

        is AppDestination.Assessment -> {
            val prompts = remember(dest.sessionSeed) {
                viewModel.buildAssessmentSession()
            }
            AssessmentScreen(
                prompts = prompts,
                allLetters = uiState.letters,
                isPlayingAudioId = isPlayingAudioId,
                defaultSlowAudio = uiState.settings.defaultSlowAudio,
                onBack = ::pop,
                onOpenLetter = { id -> push(AppDestination.LetterLesson(id)) },
                onPlayAudio = viewModel::playAudioCue,
                onRecordAttempt = viewModel::recordAttempt,
                onSaveAssessment = viewModel::saveAssessmentResult,
                onRetake = {
                    sessionSeedCounter++
                    replaceTop(AppDestination.Assessment(sessionSeedCounter))
                }
            )
        }

        AppDestination.Tabs -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                val content: @Composable (Modifier) -> Unit = { mod ->
                    when (currentTab) {
                        TopTab.HOME -> HomeScreen(
                            uiState = uiState,
                            onOpenChapter = { chId -> push(AppDestination.ChapterHub(chId)) },
                            onOpenLearnTab = { currentTab = TopTab.LEARN },
                            modifier = mod
                        )
                        TopTab.LEARN -> LearnScreen(
                            uiState = uiState,
                            onOpenChapter = { chId -> push(AppDestination.ChapterHub(chId)) },
                            modifier = mod
                        )
                        TopTab.PRACTICE -> PracticeChaptersScreen(
                            uiState = uiState,
                            onOpenChapterPractice = { chId -> push(AppDestination.ChapterPracticeHub(chId)) },
                            modifier = mod
                        )
                        TopTab.PROGRESS -> ProgressScreen(
                            uiState = uiState,
                            onOpenLetter = { id -> push(AppDestination.LetterLesson(id)) },
                            onOpenAssessment = ::openAssessment,
                            modifier = mod
                        )
                        TopTab.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            diagnosticLogs = diagnosticLogs,
                            diagnosticSizeBytes = diagnosticSizeBytes,
                            statusBanner = statusBanner,
                            onClearStatusBanner = viewModel::clearStatusBanner,
                            onSetThemeMode = viewModel::setThemeMode,
                            onSetAppLanguage = viewModel::setAppLanguage,
                            onSetLatinAid = viewModel::setShowLatinAid,
                            onSetArabicAid = viewModel::setShowArabicAid,
                            onSetIpa = viewModel::setShowIpa,
                            onSetSlowAudio = viewModel::setDefaultSlowAudio,
                            onSetReducedMotion = viewModel::setReducedMotion,
                            onSetLargeGlyphs = viewModel::setLargeGlyphs,
                            onSetOfflineDownloaded = viewModel::setOfflinePackDownloaded,
                            onBuildBackupJson = viewModel::buildBackupJson,
                            onRestoreBackupJson = viewModel::restoreFromBackupJson,
                            onFormatDiagnosticsReport = viewModel::formatDiagnosticsReport,
                            onClearDiagnostics = viewModel::clearDiagnosticsLogs,
                            onLogError = viewModel::logUiError,
                            onDeleteAllRecordings = viewModel::deleteAllRecordings,
                            onResetProgress = viewModel::resetAllProgress,
                            modifier = mod
                        )
                    }
                }

                if (useRail) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ) {
                                TopTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.localizedLabel(strings)
                                            )
                                        },
                                        label = { Text(tab.localizedLabel(strings), maxLines = 1) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                            content(Modifier.weight(1f))
                        }
                    }
                } else {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            Column {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    tonalElevation = 0.dp,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    TopTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.localizedLabel(strings)
                                                )
                                            },
                                            label = { Text(tab.localizedLabel(strings), maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        content(Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}
