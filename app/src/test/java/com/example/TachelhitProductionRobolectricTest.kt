package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupImportResult
import com.example.data.backup.BackupSerializer
import com.example.data.diagnostics.AppInfoProvider
import com.example.data.diagnostics.AppLogger
import com.example.data.diagnostics.LogLevel
import com.example.data.local.AppDatabase
import com.example.data.local.ProgressRepositoryImpl
import com.example.domain.engine.ReviewSchedulerImpl
import com.example.domain.model.AppLanguage
import com.example.domain.model.AssessmentResult
import com.example.domain.model.ExerciseKind
import com.example.domain.model.SkillSummary
import com.example.domain.model.SkillType
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TachelhitProductionRobolectricTest {

    @Test
    fun packageManagerReturnsRealAppNameAndVersion() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val info = AppInfoProvider.get(context)
        assertEquals("Tachelhit", info.appName)
        assertEquals("1.2.0", info.versionName)
        assertEquals(3L, info.versionCode)
    }

    @Test
    fun roomChapterIsolationAndBackupRoundTripWork() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = ProgressRepositoryImpl(
                database = db,
                progressDao = db.progressDao(),
                attemptDao = db.attemptDao(),
                assessmentDao = db.assessmentDao(),
                reviewScheduler = ReviewSchedulerImpl()
            )
            repo.recordAttempt("tif_ya", SkillType.VISUAL_RECOGNITION, ExerciseKind.FIND_THE_LETTER, true, 1200L, null, "ch1_alphabet")
            repo.recordAttempt("vocab_hi", SkillType.WORD_READING, ExerciseKind.BUILD_A_WORD, true, 1800L, null, "ch2_vocabulary")
            repo.saveAssessment(
                AssessmentResult(
                    timestamp = 123456L,
                    totalQuestions = 10,
                    correctQuestions = 8,
                    skillBreakdown = listOf(SkillSummary(SkillType.VISUAL_RECOGNITION, 5, 4)),
                    weakLetterIds = listOf("tif_yatt")
                ),
                chapterId = "ch1_alphabet"
            )

            // Verify chapter isolation query
            val ch1Only = repo.observeChapterProgress("ch1_alphabet").first()
            assertEquals(setOf("tif_ya"), ch1Only.keys)

            // Export & validate JSON backup round-trip
            assertEquals(AppLanguage.ARABIC, UserSettings().appLanguage)
            val snapshot = repo.exportSnapshot()
            val json = BackupSerializer.exportToJson(
                packageName = context.packageName,
                versionName = "1.2.0",
                settings = UserSettings(
                    themeMode = ThemeMode.LIGHT,
                    appLanguage = AppLanguage.FRENCH,
                    showArabicAid = false
                ),
                snapshot = snapshot
            )
            val parsed = BackupSerializer.importFromJson(json, context.packageName)
            assertTrue("Expected valid backup import", parsed is BackupImportResult.Success)
            val payload = (parsed as BackupImportResult.Success).payload
            assertEquals(ThemeMode.LIGHT, payload.settings.themeMode)
            assertEquals(AppLanguage.FRENCH, payload.settings.appLanguage)
            assertEquals(false, payload.settings.showArabicAid)
            assertEquals(2, payload.snapshot.progress.size)
            assertEquals("ch2_vocabulary", payload.snapshot.itemChapterIds["vocab_hi"])

            // Clear only ch1; ch2 stays untouched
            repo.resetChapterProgress("ch1_alphabet")
            assertEquals(0, repo.observeChapterProgress("ch1_alphabet").first().size)
            assertEquals(1, repo.observeChapterProgress("ch2_vocabulary").first().size)
        } finally {
            db.close()
        }
    }

    @Test
    fun backupRejectsWrongPackageAndInvalidJson() {
        val badJson = BackupSerializer.importFromJson("{not-json", "com.aistudio.tachelhit.tifnag")
        assertTrue(badJson is BackupImportResult.Invalid)

        val wrongPkg = BackupSerializer.importFromJson(
            """{"schemaVersion":1,"packageName":"com.other.app","settings":{}}""",
            "com.aistudio.tachelhit.tifnag"
        )
        assertTrue(wrongPkg is BackupImportResult.Invalid)
    }

    @Test
    fun loggerDeduplicatesRecurringErrors() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val logger = AppLogger(context)
        val once = logger.mergeEntry(emptyList(), LogLevel.ERROR, "Audio", "Play failed", "at A.kt:1", 100L)
        val twice = logger.mergeEntry(once, LogLevel.ERROR, "Audio", "Play failed", "at A.kt:1", 250L)
        assertEquals(1, twice.size)
        assertEquals(2, twice.first().count)
        assertEquals(100L, twice.first().firstSeenMs)
        assertEquals(250L, twice.first().lastSeenMs)
    }

    @Test
    fun syllableProgressPersistsIsolatedPerChapter() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = ProgressRepositoryImpl(
                database = db,
                progressDao = db.progressDao(),
                attemptDao = db.attemptDao(),
                assessmentDao = db.assessmentDao(),
                reviewScheduler = ReviewSchedulerImpl()
            )
            repo.markLetterSeen("syl_yab_ya", "ch1_alphabet")
            repo.recordAttempt("syl_yab_ya", SkillType.SOUND_ASSOCIATION, ExerciseKind.HEAR_AND_CHOOSE, true, 1100L, null, "ch1_alphabet")
            repo.recordAttempt("syl_ch2_demo", SkillType.VISUAL_RECOGNITION, ExerciseKind.FIND_THE_LETTER, true, 900L, null, "ch2_vocabulary")

            val ch1 = repo.observeChapterProgress("ch1_alphabet").first()
            val ch2 = repo.observeChapterProgress("ch2_vocabulary").first()
            assertEquals(setOf("syl_yab_ya"), ch1.keys)
            assertEquals(1, ch1["syl_yab_ya"]?.soundCorrectCount)
            assertEquals(setOf("syl_ch2_demo"), ch2.keys)
        } finally {
            db.close()
        }
    }
}
