package com.example.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.example.data.backup.BackupSerializer
import com.example.data.diagnostics.AppInfoProvider
import com.example.data.diagnostics.AppLogger
import com.example.data.diagnostics.DiagnosticLogEntry
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemeMode
import com.example.ui.components.InfoNoteBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.TachelhitHeaderBar
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.extraCopyFor
import com.example.ui.theme.PeriwinkleBorder
import com.example.ui.viewmodel.AppUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val SUPPORT_URL = "https://ko-fi.com/P5P21ZQGK2"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: AppUiState,
    diagnosticLogs: List<DiagnosticLogEntry>,
    diagnosticSizeBytes: Long,
    statusBanner: String?,
    onClearStatusBanner: () -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetAppLanguage: (AppLanguage) -> Unit,
    onSetLatinAid: (Boolean) -> Unit,
    onSetArabicAid: (Boolean) -> Unit,
    onSetIpa: (Boolean) -> Unit,
    onSetSlowAudio: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetLargeGlyphs: (Boolean) -> Unit,
    onSetOfflineDownloaded: (Boolean) -> Unit,
    onBuildBackupJson: suspend (packageName: String, versionName: String) -> String,
    onRestoreBackupJson: (rawJson: String, packageName: String) -> Unit,
    onFormatDiagnosticsReport: () -> String,
    onClearDiagnostics: () -> Unit,
    onLogError: (tag: String, msg: String, err: Throwable?) -> Unit,
    onDeleteAllRecordings: () -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appInfo = remember(context) { AppInfoProvider.get(context) }
    val strings = LocalAppStrings.current
    val extra = extraCopyFor(LocalAppLanguage.current)
    val s = uiState.settings

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showClearLogsDialog by remember { mutableStateOf(false) }
    var showLogsViewer by remember { mutableStateOf(false) }
    var localFeedback by remember { mutableStateOf<String?>(null) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onBuildBackupJson(appInfo.packageName, appInfo.versionName)
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Unable to open output stream")
                    }
                }.onSuccess {
                    localFeedback = strings.backupSavedMsg
                }.onFailure { err ->
                    onLogError("Backup", "Failed to save JSON backup", err)
                    localFeedback = strings.backupErrorMsg
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        val stream = context.contentResolver.openInputStream(uri)
                            ?: error("Unable to read selected file")
                        stream.use { input ->
                            val bytes = input.readBytes()
                            if (bytes.size > BackupSerializer.MAX_IMPORT_BYTES) {
                                error("File exceeds 2 MB limit")
                            }
                            bytes.toString(Charsets.UTF_8)
                        }
                    }
                }.onSuccess { raw ->
                    onRestoreBackupJson(raw, appInfo.packageName)
                }.onFailure { err ->
                    onLogError("Backup", "Failed to read backup file", err)
                    localFeedback = "${strings.backupErrorMsg}: ${err.message}"
                }
            }
        }
    }

    val saveDiagnosticsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val report = onFormatDiagnosticsReport()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(report.toByteArray(Charsets.UTF_8))
                        } ?: error("Unable to open output stream")
                    }
                }.onSuccess {
                    localFeedback = strings.backupSavedMsg
                }.onFailure { err ->
                    onLogError("Diagnostics", "Failed to save diagnostics report", err)
                    localFeedback = strings.backupErrorMsg
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.confirmResetTitle) },
            text = { Text(strings.confirmResetBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(strings.resetProgress) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text(strings.cancelLabel) }
            }
        )
    }

    if (showClearLogsDialog) {
        AlertDialog(
            onDismissRequest = { showClearLogsDialog = false },
            title = { Text(strings.confirmClearLogsTitle) },
            text = { Text(strings.confirmClearLogsBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showClearLogsDialog = false
                        onClearDiagnostics()
                        localFeedback = strings.logsClearedMsg
                    }
                ) { Text(strings.clearLabel) }
            },
            dismissButton = {
                TextButton(onClick = { showClearLogsDialog = false }) { Text(strings.cancelLabel) }
            }
        )
    }

    if (showLogsViewer) {
        val reportText = remember(diagnosticLogs, diagnosticSizeBytes) { onFormatDiagnosticsReport() }
        AlertDialog(
            onDismissRequest = { showLogsViewer = false },
            title = { Text("${strings.diagnosticsTitle} (${diagnosticLogs.size})") },
            text = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    Text(
                        text = reportText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    copyToClipboard(context, "Tachelhit Diagnostics", reportText)
                    Toast.makeText(context, strings.logsCopiedMsg, Toast.LENGTH_SHORT).show()
                }) { Text(strings.copyLabel) }
            },
            dismissButton = {
                TextButton(onClick = { showLogsViewer = false }) { Text(strings.closeLabel) }
            }
        )
    }

    val tabs = listOf(
        strings.settingsTabGeneral,
        strings.settingsTabData,
        strings.settingsTabAbout
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TachelhitHeaderBar(
            title = strings.settingsTitle,
            subtitle = strings.settingsSubtitle
        )

        // Compact 3-tab switcher so Settings stays short & easy to scan
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { positions ->
                        if (selectedTab < positions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                                height = 3.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                ) {
                    tabs.forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = {
                                Text(
                                    text = label,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_tab_$index")
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val message = statusBanner ?: localFeedback
                if (message != null) {
                    item {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = {
                                    onClearStatusBanner()
                                    localFeedback = null
                                }) { Text(strings.okLabel) }
                            }
                        }
                    }
                }

                when (selectedTab) {
                    // TAB 0 — General: Language (AR default / FR), Theme, Script aids, Audio/Accessibility
                    0 -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.Translate,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = strings.languageTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = strings.languageSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AppLanguage.entries.forEach { lang ->
                                            FilterChip(
                                                selected = s.appLanguage == lang,
                                                onClick = { onSetAppLanguage(lang) },
                                                label = { Text(lang.nativeLabel, maxLines = 1) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("lang_chip_${lang.code}")
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(10.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        text = strings.appearanceTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.appearanceSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ThemeMode.entries.forEach { mode ->
                                            FilterChip(
                                                selected = s.themeMode == mode,
                                                onClick = { onSetThemeMode(mode) },
                                                label = { Text(strings.themeLabel(mode), maxLines = 1) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("theme_chip_${mode.name.lowercase()}")
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = strings.scriptAidsTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    SettingSwitchRow(
                                        title = strings.showLatinTitle,
                                        subtitle = strings.showLatinSubtitle,
                                        checked = s.showLatinAid,
                                        onCheckedChange = onSetLatinAid,
                                        tag = "setting_latin_aid"
                                    )
                                    SettingSwitchRow(
                                        title = strings.showArabicTitle,
                                        subtitle = strings.showArabicSubtitle,
                                        checked = s.showArabicAid,
                                        onCheckedChange = onSetArabicAid,
                                        tag = "setting_arabic_aid"
                                    )
                                    SettingSwitchRow(
                                        title = strings.showIpaTitle,
                                        subtitle = strings.showIpaSubtitle,
                                        checked = s.showIpa,
                                        onCheckedChange = onSetIpa,
                                        tag = "setting_ipa"
                                    )
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                    Text(
                                        text = strings.audioAccessibilityTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    SettingSwitchRow(
                                        title = strings.slowAudioTitle,
                                        subtitle = strings.slowAudioSubtitle,
                                        checked = s.defaultSlowAudio,
                                        onCheckedChange = onSetSlowAudio,
                                        tag = "setting_slow_audio"
                                    )
                                    SettingSwitchRow(
                                        title = strings.largeGlyphsTitle,
                                        subtitle = strings.largeGlyphsSubtitle,
                                        checked = s.largeGlyphs,
                                        onCheckedChange = onSetLargeGlyphs,
                                        tag = "setting_large_glyphs"
                                    )
                                    SettingSwitchRow(
                                        title = strings.reducedMotionTitle,
                                        subtitle = strings.reducedMotionSubtitle,
                                        checked = s.reducedMotion,
                                        onCheckedChange = onSetReducedMotion,
                                        tag = "setting_reduced_motion"
                                    )
                                    SettingSwitchRow(
                                        title = strings.offlinePackTitle,
                                        subtitle = strings.offlinePackSubtitle,
                                        checked = s.offlinePackDownloaded,
                                        onCheckedChange = onSetOfflineDownloaded,
                                        tag = "setting_offline"
                                    )
                                }
                            }
                        }
                    }

                    // TAB 1 — Data: SAF Backup/Restore, Diagnostics, Privacy/Reset
                    1 -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SectionHeader(
                                        title = strings.backupTitle,
                                        subtitle = strings.backupSubtitle
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = {
                                                val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                                                exportBackupLauncher.launch("tachelhit-backup-$stamp.json")
                                            },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("settings_backup_export")
                                        ) {
                                            Icon(Icons.Outlined.Download, null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(strings.exportJson, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                            },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("settings_backup_import")
                                        ) {
                                            Icon(Icons.Outlined.Upload, null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(strings.importJson, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val kb = String.format(Locale.US, "%.1f", diagnosticSizeBytes / 1024f)
                                    val maxKb = AppLogger.MAX_TOTAL_BYTES / 1024
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.BugReport,
                                            null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(strings.diagnosticsTitle, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = "${diagnosticLogs.size}  •  $kb / $maxKb KB",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = { showLogsViewer = true },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("diagnostics_view_btn")
                                        ) { Text(strings.viewLabel) }
                                        OutlinedButton(
                                            onClick = {
                                                copyToClipboard(context, "Tachelhit Diagnostics", onFormatDiagnosticsReport())
                                                localFeedback = strings.logsCopiedMsg
                                            },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.copyLabel)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
                                                saveDiagnosticsLauncher.launch("tachelhit-diagnostics-$stamp.txt")
                                            },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Outlined.Save, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.saveLabel)
                                        }
                                        OutlinedButton(
                                            onClick = { shareText(context, "Tachelhit Diagnostics", onFormatDiagnosticsReport(), extra.noShareAppMsg) },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Outlined.Share, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.shareLabel)
                                        }
                                        OutlinedButton(
                                            onClick = { showClearLogsDialog = true },
                                            enabled = diagnosticLogs.isNotEmpty(),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Outlined.DeleteOutline, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.clearLabel)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                InfoNoteBanner(
                                    icon = Icons.Outlined.PrivacyTip,
                                    title = strings.privacyBannerTitle,
                                    body = strings.privacyBannerBody,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    accentColor = MaterialTheme.colorScheme.primary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onDeleteAllRecordings,
                                        enabled = uiState.localRecordingsCount > 0,
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("settings_delete_recordings")
                                    ) {
                                        Text("${strings.deleteAudioPrefix} (${uiState.localRecordingsCount})", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { showResetDialog = true },
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("settings_reset_progress")
                                    ) {
                                        Text(strings.resetProgress, color = MaterialTheme.colorScheme.error, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    // TAB 2 — About & Support
                    2 -> {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.5.dp, PeriwinkleBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_support_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.Coffee,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = strings.supportTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Text(
                                        text = strings.supportMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Button(
                                        onClick = {
                                            val opened = openExternalUrl(context, SUPPORT_URL)
                                            if (!opened) {
                                                localFeedback = strings.noBrowserMsg
                                            }
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("support_coffee_button")
                                    ) {
                                        Icon(Icons.Outlined.Coffee, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.supportButton)
                                    }
                                }
                            }
                        }

                        item {
                            val report = uiState.validationReport
                            InfoNoteBanner(
                                icon = Icons.Outlined.Info,
                                title = "${appInfo.appName}  •  v${appInfo.versionName} (${appInfo.versionCode})",
                                body = "${extra.packageLabel}: ${appInfo.packageName}\n" +
                                    "${extra.orthographyLabel}: ${extra.orthographyValue}\n" +
                                    "${extra.catalogLabel}: ${if (report?.isValid == true) "${report.letterCount} / ${report.exampleWordCount}" else extra.warningLabel}",
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun shareText(context: Context, subject: String, text: String, noAppMsg: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }.onFailure {
        Toast.makeText(context, noAppMsg, Toast.LENGTH_SHORT).show()
    }
}

private fun openExternalUrl(context: Context, url: String): Boolean {
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}
