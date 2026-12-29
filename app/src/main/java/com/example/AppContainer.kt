package com.example

import android.content.Context
import com.example.data.audio.TachelhitAudioPlayer
import com.example.data.audio.VoiceRecorderImpl
import com.example.data.content.ContentRepositoryImpl
import com.example.data.content.SyllableRepositoryImpl
import com.example.data.diagnostics.AppLogger
import com.example.data.local.AppDatabase
import com.example.data.local.ProgressRepositoryImpl
import com.example.data.local.SettingsDataStore
import com.example.domain.contract.AudioPlayer
import com.example.domain.contract.ContentRepository
import com.example.domain.contract.ProgressRepository
import com.example.domain.contract.ReviewScheduler
import com.example.domain.contract.SettingsRepository
import com.example.domain.contract.SyllableContentRepository
import com.example.domain.contract.VoiceRecorder
import com.example.domain.engine.ReviewSchedulerImpl

/**
 * Manual Dependency Injection container following SOLID Dependency Inversion.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val logger: AppLogger = AppLogger(appContext).also { it.installCrashHandler() }
    private val database: AppDatabase = AppDatabase.getInstance(appContext)

    val reviewScheduler: ReviewScheduler = ReviewSchedulerImpl()
    val contentRepository: ContentRepository = ContentRepositoryImpl()
    val syllableRepository: SyllableContentRepository = SyllableRepositoryImpl()
    val progressRepository: ProgressRepository = ProgressRepositoryImpl(
        database = database,
        progressDao = database.progressDao(),
        attemptDao = database.attemptDao(),
        assessmentDao = database.assessmentDao(),
        reviewScheduler = reviewScheduler
    )
    val settingsRepository: SettingsRepository = SettingsDataStore(appContext)
    val audioPlayer: AudioPlayer = TachelhitAudioPlayer(appContext)
    val voiceRecorder: VoiceRecorder = VoiceRecorderImpl(appContext)

    fun release() {
        audioPlayer.release()
        voiceRecorder.release()
    }
}
