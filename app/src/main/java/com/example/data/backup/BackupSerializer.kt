package com.example.data.backup

import com.example.domain.contract.ProgressBackupSnapshot
import com.example.domain.model.AppLanguage
import com.example.domain.model.AssessmentResult
import com.example.domain.model.AttemptRecord
import com.example.domain.model.ConfidenceLevel
import com.example.domain.model.ExerciseKind
import com.example.domain.model.ItemProgress
import com.example.domain.model.SkillSummary
import com.example.domain.model.SkillType
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserSettings
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val settings: UserSettings,
    val snapshot: ProgressBackupSnapshot
)

sealed interface BackupImportResult {
    data class Success(val payload: BackupPayload) : BackupImportResult
    data class Invalid(val reason: String) : BackupImportResult
}

/**
 * Validated, credential-free JSON backup/restore serializer using Android's org.json.
 * Used with Storage Access Framework (SAF) CreateDocument / OpenDocument contracts.
 */
object BackupSerializer {

    const val SCHEMA_VERSION = 1
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024 // 2 MB sanity limit

    fun exportToJson(
        packageName: String,
        versionName: String,
        settings: UserSettings,
        snapshot: ProgressBackupSnapshot,
        exportedAtMs: Long = System.currentTimeMillis()
    ): String {
        val root = JSONObject().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("packageName", packageName)
            put("appVersion", versionName)
            put("exportedAtMs", exportedAtMs)
            put("settings", JSONObject().apply {
                put("themeMode", settings.themeMode.name)
                put("appLanguage", settings.appLanguage.name)
                put("showLatinAid", settings.showLatinAid)
                put("showArabicAid", settings.showArabicAid)
                put("showIpa", settings.showIpa)
                put("defaultSlowAudio", settings.defaultSlowAudio)
                put("reducedMotion", settings.reducedMotion)
                put("largeGlyphs", settings.largeGlyphs)
                put("offlinePackDownloaded", settings.offlinePackDownloaded)
                put("introCompleted", settings.introCompleted)
            })
            put("progress", JSONArray().apply {
                snapshot.progress.forEach { p ->
                    put(JSONObject().apply {
                        put("learningItemId", p.learningItemId)
                        put("chapterId", snapshot.itemChapterIds[p.learningItemId] ?: "ch1_alphabet")
                        put("seen", p.seen)
                        put("audioPlayedCount", p.audioPlayedCount)
                        put("soundCorrectCount", p.soundCorrectCount)
                        put("soundAttemptCount", p.soundAttemptCount)
                        put("visualCorrectCount", p.visualCorrectCount)
                        put("visualAttemptCount", p.visualAttemptCount)
                        put("writingCompletedCount", p.writingCompletedCount)
                        put("recallCorrectCount", p.recallCorrectCount)
                        put("recallAttemptCount", p.recallAttemptCount)
                        put("discriminationCorrectCount", p.discriminationCorrectCount)
                        put("discriminationAttemptCount", p.discriminationAttemptCount)
                        put("wordReadingCorrectCount", p.wordReadingCorrectCount)
                        put("wordReadingAttemptCount", p.wordReadingAttemptCount)
                        put("lastReviewedAt", p.lastReviewedAt)
                        put("nextReviewAt", p.nextReviewAt)
                        put("reviewIntervalMillis", p.reviewIntervalMillis)
                        put("lastConfidence", p.lastConfidence?.name ?: JSONObject.NULL)
                        put("contentVersionSeen", p.contentVersionSeen)
                    })
                }
            })
            put("attempts", JSONArray().apply {
                snapshot.attempts.forEachIndexed { idx, a ->
                    put(JSONObject().apply {
                        put("chapterId", snapshot.attemptChapterIds.getOrElse(idx) { "ch1_alphabet" })
                        put("learningItemId", a.learningItemId)
                        put("skill", a.skill.name)
                        put("exerciseKind", a.exerciseKind.name)
                        put("isCorrect", a.isCorrect)
                        put("responseTimeMillis", a.responseTimeMillis)
                        put("confidence", a.confidence?.name ?: JSONObject.NULL)
                        put("timestamp", a.timestamp)
                    })
                }
            })
            put("assessments", JSONArray().apply {
                snapshot.assessments.forEachIndexed { idx, a ->
                    put(JSONObject().apply {
                        put("chapterId", snapshot.assessmentChapterIds.getOrElse(idx) { "ch1_alphabet" })
                        put("timestamp", a.timestamp)
                        put("totalQuestions", a.totalQuestions)
                        put("correctQuestions", a.correctQuestions)
                        put("skillBreakdown", JSONArray().apply {
                            a.skillBreakdown.forEach { s ->
                                put(JSONObject().apply {
                                    put("skill", s.skill.name)
                                    put("attempts", s.attempts)
                                    put("correct", s.correct)
                                })
                            }
                        })
                        put("weakLetterIds", JSONArray(a.weakLetterIds))
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun importFromJson(raw: String, expectedPackageName: String? = null): BackupImportResult {
        if (raw.isBlank()) return BackupImportResult.Invalid("Backup file is empty.")
        if (raw.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return BackupImportResult.Invalid("Backup file exceeds maximum supported size (2 MB).")
        }

        val root = try {
            JSONObject(raw)
        } catch (_: Exception) {
            return BackupImportResult.Invalid("File is not valid JSON.")
        }

        val schemaVersion = root.optInt("schemaVersion", -1)
        if (schemaVersion !in 1..SCHEMA_VERSION) {
            return BackupImportResult.Invalid("Unsupported backup schema version: $schemaVersion.")
        }

        val pkg = root.optString("packageName", "")
        if (expectedPackageName != null && pkg.isNotBlank() && pkg != expectedPackageName) {
            return BackupImportResult.Invalid("Backup belongs to a different app ($pkg).")
        }

        val sObj = root.optJSONObject("settings")
            ?: return BackupImportResult.Invalid("Missing 'settings' section in backup.")

        val themeMode = runCatching {
            ThemeMode.valueOf(sObj.optString("themeMode", ThemeMode.LIGHT.name))
        }.getOrDefault(ThemeMode.LIGHT)

        val appLanguage = runCatching {
            AppLanguage.valueOf(sObj.optString("appLanguage", AppLanguage.ARABIC.name))
        }.getOrDefault(AppLanguage.ARABIC)

        val settings = UserSettings(
            themeMode = themeMode,
            appLanguage = appLanguage,
            showLatinAid = sObj.optBoolean("showLatinAid", true),
            showArabicAid = sObj.optBoolean("showArabicAid", true),
            showIpa = sObj.optBoolean("showIpa", true),
            defaultSlowAudio = sObj.optBoolean("defaultSlowAudio", false),
            reducedMotion = sObj.optBoolean("reducedMotion", false),
            largeGlyphs = sObj.optBoolean("largeGlyphs", false),
            offlinePackDownloaded = sObj.optBoolean("offlinePackDownloaded", true),
            introCompleted = sObj.optBoolean("introCompleted", false)
        )

        val progressList = mutableListOf<ItemProgress>()
        val itemChapterIds = mutableMapOf<String, String>()
        val progressArr = root.optJSONArray("progress") ?: JSONArray()
        for (i in 0 until progressArr.length()) {
            val o = progressArr.optJSONObject(i) ?: continue
            val id = o.optString("learningItemId").trim()
            if (id.isEmpty()) continue
            val chId = o.optString("chapterId", "ch1_alphabet").ifBlank { "ch1_alphabet" }
            itemChapterIds[id] = chId
            val confStr = if (o.isNull("lastConfidence")) null else o.optString("lastConfidence")
            progressList.add(
                ItemProgress(
                    learningItemId = id,
                    seen = o.optBoolean("seen", false),
                    audioPlayedCount = o.optInt("audioPlayedCount", 0).coerceAtLeast(0),
                    soundCorrectCount = o.optInt("soundCorrectCount", 0).coerceAtLeast(0),
                    soundAttemptCount = o.optInt("soundAttemptCount", 0).coerceAtLeast(0),
                    visualCorrectCount = o.optInt("visualCorrectCount", 0).coerceAtLeast(0),
                    visualAttemptCount = o.optInt("visualAttemptCount", 0).coerceAtLeast(0),
                    writingCompletedCount = o.optInt("writingCompletedCount", 0).coerceAtLeast(0),
                    recallCorrectCount = o.optInt("recallCorrectCount", 0).coerceAtLeast(0),
                    recallAttemptCount = o.optInt("recallAttemptCount", 0).coerceAtLeast(0),
                    discriminationCorrectCount = o.optInt("discriminationCorrectCount", 0).coerceAtLeast(0),
                    discriminationAttemptCount = o.optInt("discriminationAttemptCount", 0).coerceAtLeast(0),
                    wordReadingCorrectCount = o.optInt("wordReadingCorrectCount", 0).coerceAtLeast(0),
                    wordReadingAttemptCount = o.optInt("wordReadingAttemptCount", 0).coerceAtLeast(0),
                    lastReviewedAt = o.optLong("lastReviewedAt", 0L).coerceAtLeast(0L),
                    nextReviewAt = o.optLong("nextReviewAt", 0L).coerceAtLeast(0L),
                    reviewIntervalMillis = o.optLong("reviewIntervalMillis", 0L).coerceAtLeast(0L),
                    lastConfidence = confStr?.let { runCatching { ConfidenceLevel.valueOf(it) }.getOrNull() },
                    contentVersionSeen = o.optInt("contentVersionSeen", 1).coerceAtLeast(1)
                )
            )
        }

        val attemptsList = mutableListOf<AttemptRecord>()
        val attemptChapterIds = mutableListOf<String>()
        val attemptsArr = root.optJSONArray("attempts") ?: JSONArray()
        for (i in 0 until attemptsArr.length()) {
            val o = attemptsArr.optJSONObject(i) ?: continue
            val itemId = o.optString("learningItemId").trim()
            if (itemId.isEmpty()) continue
            val skill = runCatching { SkillType.valueOf(o.optString("skill")) }
                .getOrDefault(SkillType.VISUAL_RECOGNITION)
            val kind = runCatching { ExerciseKind.valueOf(o.optString("exerciseKind")) }
                .getOrDefault(ExerciseKind.FIND_THE_LETTER)
            val confStr = if (o.isNull("confidence")) null else o.optString("confidence")
            attemptChapterIds.add(o.optString("chapterId", "ch1_alphabet").ifBlank { "ch1_alphabet" })
            attemptsList.add(
                AttemptRecord(
                    learningItemId = itemId,
                    skill = skill,
                    exerciseKind = kind,
                    isCorrect = o.optBoolean("isCorrect", false),
                    responseTimeMillis = o.optLong("responseTimeMillis", 0L).coerceAtLeast(0L),
                    confidence = confStr?.let { runCatching { ConfidenceLevel.valueOf(it) }.getOrNull() },
                    timestamp = o.optLong("timestamp", 0L).coerceAtLeast(0L)
                )
            )
        }

        val assessmentsList = mutableListOf<AssessmentResult>()
        val assessmentChapterIds = mutableListOf<String>()
        val assessArr = root.optJSONArray("assessments") ?: JSONArray()
        for (i in 0 until assessArr.length()) {
            val o = assessArr.optJSONObject(i) ?: continue
            val breakdown = mutableListOf<SkillSummary>()
            val bdArr = o.optJSONArray("skillBreakdown") ?: JSONArray()
            for (j in 0 until bdArr.length()) {
                val bo = bdArr.optJSONObject(j) ?: continue
                val skill = runCatching { SkillType.valueOf(bo.optString("skill")) }.getOrNull() ?: continue
                breakdown.add(
                    SkillSummary(
                        skill = skill,
                        attempts = bo.optInt("attempts", 0).coerceAtLeast(0),
                        correct = bo.optInt("correct", 0).coerceAtLeast(0)
                    )
                )
            }
            val weak = mutableListOf<String>()
            val weakArr = o.optJSONArray("weakLetterIds") ?: JSONArray()
            for (j in 0 until weakArr.length()) {
                val w = weakArr.optString(j).trim()
                if (w.isNotEmpty()) weak.add(w)
            }
            assessmentChapterIds.add(o.optString("chapterId", "ch1_alphabet").ifBlank { "ch1_alphabet" })
            assessmentsList.add(
                AssessmentResult(
                    timestamp = o.optLong("timestamp", 0L).coerceAtLeast(0L),
                    totalQuestions = o.optInt("totalQuestions", 0).coerceAtLeast(0),
                    correctQuestions = o.optInt("correctQuestions", 0).coerceAtLeast(0),
                    skillBreakdown = breakdown,
                    weakLetterIds = weak
                )
            )
        }

        return BackupImportResult.Success(
            BackupPayload(
                settings = settings,
                snapshot = ProgressBackupSnapshot(
                    progress = progressList,
                    attempts = attemptsList,
                    assessments = assessmentsList,
                    itemChapterIds = itemChapterIds,
                    attemptChapterIds = attemptChapterIds,
                    assessmentChapterIds = assessmentChapterIds
                )
            )
        )
    }
}
