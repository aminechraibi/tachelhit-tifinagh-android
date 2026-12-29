package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.backup.BackupImportResult
import com.example.data.backup.BackupSerializer
import com.example.data.diagnostics.DiagnosticLogEntry
import com.example.domain.contract.ContentValidationReport
import com.example.domain.engine.ExerciseGenerator
import com.example.domain.engine.MasteryCalculator
import com.example.domain.engine.SyllableExerciseGenerator
import com.example.domain.model.AppLanguage
import com.example.domain.model.AssessmentResult
import com.example.domain.model.AttemptRecord
import com.example.domain.model.BatchInfo
import com.example.domain.model.Chapter
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ExampleWord
import com.example.domain.model.ExerciseKind
import com.example.domain.model.ExercisePrompt
import com.example.domain.model.ItemProgress
import com.example.domain.model.LearningItem
import com.example.domain.model.MasteryState
import com.example.domain.model.SkillSummary
import com.example.domain.model.SkillType
import com.example.domain.model.SyllableActivityKind
import com.example.domain.model.SyllableConsonantSpec
import com.example.domain.model.SyllableDifficultyLevel
import com.example.domain.model.SyllableItem
import com.example.domain.model.SyllableProgressSummary
import com.example.domain.model.SyllablePrompt
import com.example.domain.model.SyllableSequence
import com.example.domain.model.SyllableVowelSpec
import com.example.domain.model.SyllableWordBridge
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardStats(
    val totalLetters: Int = 33,
    val seenCount: Int = 0,
    val familiarOrMasteredCount: Int = 0,
    val masteredCount: Int = 0,
    val dueReviewCount: Int = 0,
    val audioPlayedTotal: Int = 0,
    val writingCompletedTotal: Int = 0,
    val overallProgressFraction: Float = 0f,
    val nextRecommendedLetter: LearningItem? = null,
    val nextRecommendedReason: String = "Start with your first five vowels and anchors.",
    val skillSummaries: List<SkillSummary> = emptyList(),
    val masteryCounts: Map<MasteryState, Int> = emptyMap(),
    val dueLetterIds: List<String> = emptyList()
)

data class AppUiState(
    val settings: UserSettings = UserSettings(),
    val chapters: List<Chapter> = emptyList(),
    val batches: List<BatchInfo> = emptyList(),
    val letters: List<LearningItem> = emptyList(),
    val exampleWords: List<ExampleWord> = emptyList(),
    val progressMap: Map<String, ItemProgress> = emptyMap(),
    val recentAttempts: List<AttemptRecord> = emptyList(),
    val latestAssessment: AssessmentResult? = null,
    val stats: DashboardStats = DashboardStats(),
    val validationReport: ContentValidationReport? = null,
    val localRecordingsCount: Int = 0,
    val syllableProgress: SyllableProgressSummary = SyllableProgressSummary()
)

class MainViewModel(private val container: AppContainer) : ViewModel() {

    private val chapters = container.contentRepository.getChapters()
    private val batches = container.contentRepository.getBatches()
    private val letters = container.contentRepository.getAllLetters()
    private val exampleWords = container.contentRepository.getExampleWords()
    private val validationReport = container.contentRepository.getValidationReport()

    val isPlayingAudioId: StateFlow<String?> = container.audioPlayer.isPlayingId
    val isRecordingVoice: StateFlow<Boolean> = container.voiceRecorder.isRecording
    val isPlayingRecording: StateFlow<Boolean> = container.voiceRecorder.isPlayingRecording

    val diagnosticLogs: StateFlow<List<DiagnosticLogEntry>> = container.logger.entries
    val diagnosticSizeBytes: StateFlow<Long> = container.logger.sizeBytes

    private val _recordingsRevision = MutableStateFlow(0)
    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val uiState: StateFlow<AppUiState> = combine(
        container.settingsRepository.settings,
        container.progressRepository.observeAllProgress(),
        container.progressRepository.observeRecentAttempts(120),
        container.progressRepository.observeLatestAssessment(),
        _recordingsRevision
    ) { settings, progressMap, attempts, latestAssessment, _ ->
        val stats = buildStats(progressMap, attempts)
        val syllableProgress = buildSyllableProgress(progressMap, "ch1_alphabet")
        AppUiState(
            settings = settings,
            chapters = chapters,
            batches = batches,
            letters = letters,
            exampleWords = exampleWords,
            progressMap = progressMap,
            recentAttempts = attempts,
            latestAssessment = latestAssessment,
            stats = stats,
            validationReport = validationReport,
            localRecordingsCount = container.voiceRecorder.totalRecordingsCount(),
            syllableProgress = syllableProgress
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppUiState(
            chapters = chapters,
            batches = batches,
            letters = letters,
            exampleWords = exampleWords,
            validationReport = validationReport
        )
    )

    private fun buildStats(
        progressMap: Map<String, ItemProgress>,
        attempts: List<AttemptRecord>
    ): DashboardStats {
        val now = System.currentTimeMillis()
        val masteryMap = mutableMapOf<MasteryState, Int>()
        MasteryState.entries.forEach { masteryMap[it] = 0 }

        var seen = 0
        var familiarOrMastered = 0
        var mastered = 0
        var audioTotal = 0
        var writingTotal = 0

        letters.forEach { item ->
            val p = progressMap[item.id]
            val state = MasteryCalculator.calculate(p, now)
            masteryMap[state] = (masteryMap[state] ?: 0) + 1
            if (p != null && (p.seen || p.totalAttempts > 0 || p.writingCompletedCount > 0)) {
                seen++
            }
            if (state == MasteryState.FAMILIAR || state == MasteryState.MASTERED) {
                familiarOrMastered++
            }
            if (state == MasteryState.MASTERED) mastered++
            audioTotal += p?.audioPlayedCount ?: 0
            writingTotal += p?.writingCompletedCount ?: 0
        }

        val letterIds = letters.map { it.id }.toSet()
        val dueIds = container.reviewScheduler.getDueItemIds(
            progressMap.filterKeys { it in letterIds },
            now
        )
        val firstNew = letters.firstOrNull { (progressMap[it.id]?.seen ?: false).not() }
        val firstReview = dueIds.firstOrNull()?.let { id -> letters.find { it.id == id } }
        val nextLetter = firstReview ?: firstNew ?: letters.firstOrNull()
        val nextReason = when {
            firstReview != null -> "${dueIds.size} letter${if (dueIds.size == 1) "" else "s"} ready for spaced review"
            seen == 0 -> "Start Batch 1: vowels & anchors"
            firstNew != null -> "Continue Batch ${firstNew.batchId}: learn ${firstNew.glyph} (${firstNew.name})"
            else -> "All 33 letters introduced — refine mastery"
        }

        val skills = SkillType.entries.map { skill ->
            val skillAttempts = attempts.filter { it.skill == skill }
            SkillSummary(
                skill = skill,
                attempts = skillAttempts.size,
                correct = skillAttempts.count { it.isCorrect }
            )
        }

        val progressFraction = if (letters.isEmpty()) 0f else {
            ((seen * 0.45f) + (familiarOrMastered * 0.55f)) / letters.size.toFloat()
        }.coerceIn(0f, 1f)

        return DashboardStats(
            totalLetters = letters.size,
            seenCount = seen,
            familiarOrMasteredCount = familiarOrMastered,
            masteredCount = mastered,
            dueReviewCount = dueIds.size,
            audioPlayedTotal = audioTotal,
            writingCompletedTotal = writingTotal,
            overallProgressFraction = progressFraction,
            nextRecommendedLetter = nextLetter,
            nextRecommendedReason = nextReason,
            skillSummaries = skills,
            masteryCounts = masteryMap,
            dueLetterIds = dueIds
        )
    }

    private fun buildSyllableProgress(
        progressMap: Map<String, ItemProgress>,
        chapterId: String
    ): SyllableProgressSummary {
        val syllables = container.syllableRepository.getSyllables(chapterId)
        if (syllables.isEmpty()) return SyllableProgressSummary()
        val now = System.currentTimeMillis()
        var seen = 0
        var practised = 0
        var mastered = 0
        syllables.forEach { s ->
            val p = progressMap[s.id] ?: return@forEach
            if (p.seen || p.totalAttempts > 0 || p.audioPlayedCount > 0) seen++
            if (p.totalAttempts > 0) practised++
            if (MasteryCalculator.calculate(p, now) == MasteryState.MASTERED) mastered++
        }
        val fraction = ((seen * 0.4f) + (practised * 0.6f)) / syllables.size.toFloat()
        val unlockedLevel = when {
            practised >= 12 -> 6
            practised >= 8 -> 5
            practised >= 5 -> 4
            practised >= 3 -> 3
            seen >= 2 -> 2
            else -> 1
        }
        return SyllableProgressSummary(
            totalSyllables = syllables.size,
            seenCount = seen,
            practisedCount = practised,
            masteredCount = mastered,
            progressFraction = fraction.coerceIn(0f, 1f),
            unlockedLevel = unlockedLevel
        )
    }

    fun getSyllableVowels(chapterId: String): List<SyllableVowelSpec> =
        container.syllableRepository.getVowels(chapterId)

    fun getSyllableConsonants(chapterId: String): List<SyllableConsonantSpec> =
        container.syllableRepository.getConsonants(chapterId)

    fun getSyllables(chapterId: String): List<SyllableItem> =
        container.syllableRepository.getSyllables(chapterId)

    fun combineSyllable(chapterId: String, consonantId: String, vowelId: String): SyllableItem? =
        container.syllableRepository.combine(chapterId, consonantId, vowelId)

    fun getSyllableSequences(chapterId: String): List<SyllableSequence> =
        container.syllableRepository.getSequences(chapterId)

    fun getSyllableWordBridges(chapterId: String): List<SyllableWordBridge> =
        container.syllableRepository.getWordBridges(chapterId)

    fun buildSyllableSession(
        chapterId: String,
        kind: SyllableActivityKind,
        level: SyllableDifficultyLevel,
        seed: Int,
        count: Int = 6
    ): List<SyllablePrompt> = SyllableExerciseGenerator.generateSession(
        kind = kind,
        level = level,
        syllables = container.syllableRepository.getSyllables(chapterId),
        consonants = container.syllableRepository.getConsonants(chapterId),
        vowels = container.syllableRepository.getVowels(chapterId),
        count = count,
        seed = seed,
        reducedMotion = uiState.value.settings.reducedMotion
    )

    fun markSyllableSeen(syllableId: String, chapterId: String = "ch1_alphabet") {
        viewModelScope.launch {
            runCatching { container.progressRepository.markLetterSeen(syllableId, chapterId) }
                .onFailure { container.logger.error("Syllables", "Failed to mark syllable seen", it) }
        }
    }

    fun recordSyllableAttempt(
        syllableId: String,
        kind: SyllableActivityKind,
        isCorrect: Boolean,
        responseTimeMillis: Long,
        chapterId: String = "ch1_alphabet"
    ) {
        val mappedExercise = when (kind) {
            SyllableActivityKind.DISCOVER -> ExerciseKind.FIND_THE_LETTER
            SyllableActivityKind.LISTEN_IDENTIFY -> ExerciseKind.HEAR_AND_CHOOSE
            SyllableActivityKind.READ_ALOUD -> ExerciseKind.LETTER_TO_SOUND
            SyllableActivityKind.BUILD_SYLLABLE -> ExerciseKind.BUILD_A_WORD
            SyllableActivityKind.MEMORY_CHALLENGE -> ExerciseKind.MEMORY_MATCH
            SyllableActivityKind.QUICK_CHALLENGE -> ExerciseKind.QUICK_FLASH
        }
        viewModelScope.launch {
            runCatching {
                container.progressRepository.recordAttempt(
                    itemId = syllableId,
                    skill = kind.primarySkill,
                    exerciseKind = mappedExercise,
                    isCorrect = isCorrect,
                    responseTimeMillis = responseTimeMillis,
                    confidence = null,
                    chapterId = chapterId
                )
            }.onFailure { container.logger.error("Syllables", "Failed to record syllable attempt", it) }
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun markLetterSeen(itemId: String) {
        viewModelScope.launch {
            runCatching { container.progressRepository.markLetterSeen(itemId, "ch1_alphabet") }
                .onFailure { container.logger.error("Progress", "Failed to mark letter seen", it) }
        }
    }

    fun playAudioCue(itemId: String, cueText: String, slow: Boolean? = null) {
        val useSlow = slow ?: uiState.value.settings.defaultSlowAudio
        container.audioPlayer.playCue(itemId, cueText, useSlow)
        viewModelScope.launch {
            runCatching { container.progressRepository.markAudioPlayed(itemId, "ch1_alphabet") }
                .onFailure { container.logger.error("Audio", "Failed to record audio play", it) }
        }
    }

    fun stopAudio() = container.audioPlayer.stop()

    fun hasRecording(itemId: String): Boolean = container.voiceRecorder.hasRecording(itemId)

    fun startVoiceRecord(itemId: String) {
        container.audioPlayer.stop()
        if (!container.voiceRecorder.startRecording(itemId)) {
            container.logger.warn("VoiceRecorder", "Unable to start local recording for $itemId")
        }
    }

    fun stopVoiceRecord() {
        container.voiceRecorder.stopRecording()
        _recordingsRevision.value++
    }

    fun playCompareVoice(itemId: String, referenceCue: String) {
        val useSlow = uiState.value.settings.defaultSlowAudio
        container.audioPlayer.playCue("cmp_$itemId", referenceCue, useSlow)
        viewModelScope.launch {
            kotlinx.coroutines.delay(1450L)
            container.audioPlayer.stop()
            container.voiceRecorder.playRecording(itemId)
        }
    }

    fun deleteVoiceRecording(itemId: String) {
        container.voiceRecorder.deleteRecording(itemId)
        _recordingsRevision.value++
    }

    fun deleteAllRecordings() {
        container.voiceRecorder.deleteAllRecordings()
        _recordingsRevision.value++
    }

    fun markWritingCompleted(itemId: String, confidence: ConfidenceLevel? = null) {
        viewModelScope.launch {
            runCatching { container.progressRepository.markWritingCompleted(itemId, confidence, "ch1_alphabet") }
                .onFailure { container.logger.error("Progress", "Failed to save writing practice", it) }
        }
    }

    fun recordAttempt(
        itemId: String,
        skill: SkillType,
        exerciseKind: ExerciseKind,
        isCorrect: Boolean,
        responseTimeMillis: Long,
        confidence: ConfidenceLevel? = null
    ) {
        viewModelScope.launch {
            runCatching {
                container.progressRepository.recordAttempt(
                    itemId = itemId,
                    skill = skill,
                    exerciseKind = exerciseKind,
                    isCorrect = isCorrect,
                    responseTimeMillis = responseTimeMillis,
                    confidence = confidence,
                    chapterId = "ch1_alphabet"
                )
            }.onFailure { container.logger.error("Progress", "Failed to record attempt", it) }
        }
    }

    fun buildExerciseSession(
        kind: ExerciseKind,
        reviewOnly: Boolean = false,
        batchId: Int? = null,
        count: Int = 6
    ): List<ExercisePrompt> {
        val state = uiState.value
        val pool = when {
            batchId != null -> letters.filter { it.batchId == batchId }
            reviewOnly && state.stats.dueLetterIds.isNotEmpty() -> {
                state.stats.dueLetterIds.mapNotNull { id -> letters.find { it.id == id } }
            }
            else -> {
                val introduced = letters.filter {
                    val p = state.progressMap[it.id]
                    p != null && (p.seen || p.totalAttempts > 0)
                }
                if (introduced.size >= 4) introduced else letters.take(10)
            }
        }
        return ExerciseGenerator.generateSession(
            kind = kind,
            pool = pool,
            allLetters = letters,
            exampleWords = exampleWords,
            count = count
        )
    }

    fun buildAssessmentSession(): List<ExercisePrompt> {
        val state = uiState.value
        val introduced = letters.filter {
            val p = state.progressMap[it.id]
            p != null && (p.seen || p.totalAttempts > 0)
        }
        val pool = if (introduced.size >= 5) introduced else letters.take(10)
        val kinds = listOf(
            ExerciseKind.FIND_THE_LETTER,
            ExerciseKind.HEAR_AND_CHOOSE,
            ExerciseKind.LETTER_TO_SOUND,
            ExerciseKind.LISTEN_DETECTIVE,
            ExerciseKind.ODD_ONE_OUT,
            ExerciseKind.MISSING_LETTER,
            ExerciseKind.FIND_THE_LETTER,
            ExerciseKind.HEAR_AND_CHOOSE,
            ExerciseKind.LETTER_TO_SOUND,
            ExerciseKind.LISTEN_DETECTIVE
        )
        return kinds.mapIndexed { idx, kind ->
            ExerciseGenerator.generateSession(
                kind = kind,
                pool = pool,
                allLetters = letters,
                exampleWords = exampleWords,
                count = 1,
                seed = (System.currentTimeMillis().toInt() + idx * 97)
            ).first()
        }
    }

    fun saveAssessmentResult(result: AssessmentResult) {
        viewModelScope.launch {
            runCatching { container.progressRepository.saveAssessment(result, "ch1_alphabet") }
                .onFailure { container.logger.error("Assessment", "Failed to save assessment", it) }
        }
    }

    // Backup & Restore (SAF JSON)
    suspend fun buildBackupJson(packageName: String, versionName: String): String {
        val snapshot = container.progressRepository.exportSnapshot()
        return BackupSerializer.exportToJson(
            packageName = packageName,
            versionName = versionName,
            settings = uiState.value.settings,
            snapshot = snapshot
        )
    }

    fun restoreFromBackupJson(rawJson: String, expectedPackageName: String) {
        viewModelScope.launch {
            when (val result = BackupSerializer.importFromJson(rawJson, expectedPackageName)) {
                is BackupImportResult.Invalid -> {
                    container.logger.warn("Backup", "Rejected invalid import: ${result.reason}")
                    _statusBanner.value = "Import failed: ${result.reason}"
                }
                is BackupImportResult.Success -> {
                    runCatching {
                        val s = result.payload.settings
                        container.progressRepository.restoreSnapshot(result.payload.snapshot)
                        container.settingsRepository.setThemeMode(s.themeMode)
                        container.settingsRepository.setAppLanguage(s.appLanguage)
                        container.settingsRepository.setShowLatinAid(s.showLatinAid)
                        container.settingsRepository.setShowArabicAid(s.showArabicAid)
                        container.settingsRepository.setShowIpa(s.showIpa)
                        container.settingsRepository.setDefaultSlowAudio(s.defaultSlowAudio)
                        container.settingsRepository.setReducedMotion(s.reducedMotion)
                        container.settingsRepository.setLargeGlyphs(s.largeGlyphs)
                        container.settingsRepository.setOfflinePackDownloaded(s.offlinePackDownloaded)
                        container.settingsRepository.setIntroCompleted(s.introCompleted)
                    }.onSuccess {
                        _statusBanner.value = "Backup restored (${result.payload.snapshot.progress.size} letter records)."
                    }.onFailure { err ->
                        container.logger.error("Backup", "Failed to restore backup", err)
                        _statusBanner.value = "Could not restore backup: ${err.message}"
                    }
                }
            }
        }
    }

    // Diagnostics actions
    fun formatDiagnosticsReport(): String = container.logger.formatExportReport()

    fun clearDiagnosticsLogs() {
        viewModelScope.launch { container.logger.clearLogs() }
    }

    fun logUiError(tag: String, message: String, throwable: Throwable? = null) {
        container.logger.error(tag, message, throwable)
    }

    // Settings updates
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { container.settingsRepository.setThemeMode(mode) }
    fun setAppLanguage(language: AppLanguage) = viewModelScope.launch { container.settingsRepository.setAppLanguage(language) }
    fun setShowLatinAid(show: Boolean) = viewModelScope.launch { container.settingsRepository.setShowLatinAid(show) }
    fun setShowArabicAid(show: Boolean) = viewModelScope.launch { container.settingsRepository.setShowArabicAid(show) }
    fun setShowIpa(show: Boolean) = viewModelScope.launch { container.settingsRepository.setShowIpa(show) }
    fun setDefaultSlowAudio(slow: Boolean) = viewModelScope.launch { container.settingsRepository.setDefaultSlowAudio(slow) }
    fun setReducedMotion(reduced: Boolean) = viewModelScope.launch { container.settingsRepository.setReducedMotion(reduced) }
    fun setLargeGlyphs(large: Boolean) = viewModelScope.launch { container.settingsRepository.setLargeGlyphs(large) }
    fun setOfflinePackDownloaded(dl: Boolean) = viewModelScope.launch { container.settingsRepository.setOfflinePackDownloaded(dl) }
    fun setIntroCompleted(done: Boolean) = viewModelScope.launch { container.settingsRepository.setIntroCompleted(done) }

    fun resetChapterProgress(chapterId: String) = viewModelScope.launch {
        runCatching { container.progressRepository.resetChapterProgress(chapterId) }
            .onSuccess { _statusBanner.value = "Chapter progress cleared." }
            .onFailure { container.logger.error("Progress", "Failed to reset chapter $chapterId", it) }
    }

    fun resetAllProgress() = viewModelScope.launch {
        runCatching {
            container.progressRepository.resetAllProgress()
            container.voiceRecorder.deleteAllRecordings()
            _recordingsRevision.value++
        }.onSuccess {
            _statusBanner.value = "All local progress and recordings cleared."
        }.onFailure {
            container.logger.error("Progress", "Failed to reset progress", it)
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(container) as T
        }
    }
}
