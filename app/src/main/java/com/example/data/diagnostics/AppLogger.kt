package com.example.data.diagnostics

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class LogLevel { WARN, ERROR, CRASH }

data class DiagnosticLogEntry(
    val signature: String,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val stackTrace: String,
    val count: Int,
    val firstSeenMs: Long,
    val lastSeenMs: Long
)

data class AppVersionInfo(
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val packageName: String
)

object AppInfoProvider {
    fun get(context: Context): AppVersionInfo {
        val pm = context.packageManager
        val pkgName = context.packageName
        val appName = runCatching {
            val appInfo = pm.getApplicationInfo(pkgName, 0)
            pm.getApplicationLabel(appInfo).toString()
        }.getOrElse {
            runCatching { context.applicationInfo.loadLabel(pm).toString() }.getOrDefault("Tachelhit")
        }

        val pInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(pkgName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkgName, 0)
            }
        }.getOrNull()

        val vName = pInfo?.versionName ?: "unknown"
        val vCode = if (pInfo != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pInfo.longVersionCode
            else @Suppress("DEPRECATION") pInfo.versionCode.toLong()
        } else 0L

        return AppVersionInfo(
            appName = appName,
            versionName = vName,
            versionCode = vCode,
            packageName = pkgName
        )
    }
}

/**
 * Lightweight, local-only, asynchronous diagnostic logger.
 * - Strict 500 KB maximum storage cap (auto-evicts oldest entries).
 * - Deduplicates recurring errors using signature + occurrence count + first/last timestamps.
 * - Never logs credentials or personal user data.
 */
class AppLogger(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    private val _entries = MutableStateFlow<List<DiagnosticLogEntry>>(emptyList())
    val entries: StateFlow<List<DiagnosticLogEntry>> = _entries.asStateFlow()

    private val _sizeBytes = MutableStateFlow(0L)
    val sizeBytes: StateFlow<Long> = _sizeBytes.asStateFlow()

    private var uncaughtInstalled = false

    private fun logFile(): File {
        val dir = File(context.filesDir, "diagnostics")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "diagnostics_log.json")
    }

    init {
        scope.launch { loadFromDisk() }
    }

    fun installCrashHandler() {
        if (uncaughtInstalled) return
        uncaughtInstalled = true
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                recordSync(
                    level = LogLevel.CRASH,
                    tag = "Uncaught/${thread.name}",
                    message = throwable.message ?: throwable.javaClass.simpleName,
                    throwable = throwable
                )
            } catch (_: Exception) {
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    fun warn(tag: String, message: String) = enqueue(LogLevel.WARN, tag, message, null)

    fun error(tag: String, message: String, throwable: Throwable? = null) =
        enqueue(LogLevel.ERROR, tag, message, throwable)

    private fun enqueue(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        scope.launch {
            mutex.withLock {
                val now = System.currentTimeMillis()
                val updated = mergeEntry(
                    current = _entries.value,
                    level = level,
                    tag = tag,
                    message = sanitize(message),
                    stackTrace = sanitize(throwable?.stackTraceToString().orEmpty()).take(4000),
                    now = now
                )
                val bytes = persistTrimmed(updated)
                _entries.value = parseJson(bytes.toString(Charsets.UTF_8))
                _sizeBytes.value = bytes.size.toLong()
            }
        }
    }

    private fun recordSync(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        val now = System.currentTimeMillis()
        val current = runCatching {
            val file = logFile()
            if (file.exists()) parseJson(file.readText(Charsets.UTF_8)) else emptyList()
        }.getOrDefault(emptyList())
        val updated = mergeEntry(
            current = current,
            level = level,
            tag = tag,
            message = sanitize(message),
            stackTrace = sanitize(throwable?.stackTraceToString().orEmpty()).take(4000),
            now = now
        )
        val bytes = persistTrimmed(updated)
        _entries.value = parseJson(bytes.toString(Charsets.UTF_8))
        _sizeBytes.value = bytes.size.toLong()
    }

    suspend fun clearLogs() {
        mutex.withLock {
            val file = logFile()
            if (file.exists()) file.delete()
            _entries.value = emptyList()
            _sizeBytes.value = 0L
        }
    }

    suspend fun reload() {
        loadFromDisk()
    }

    private suspend fun loadFromDisk() {
        mutex.withLock {
            val file = logFile()
            if (!file.exists()) {
                _entries.value = emptyList()
                _sizeBytes.value = 0L
                return
            }
            val content = runCatching { file.readText(Charsets.UTF_8) }.getOrDefault("")
            val parsed = parseJson(content)
            _entries.value = parsed
            _sizeBytes.value = file.length()
        }
    }

    fun formatExportReport(): String {
        val info = AppInfoProvider.get(context)
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val sb = StringBuilder()
        sb.appendLine("=== ${info.appName} Diagnostics Report ===")
        sb.appendLine("Package: ${info.packageName}")
        sb.appendLine("Version: ${info.versionName} (code ${info.versionCode})")
        sb.appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
        sb.appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        sb.appendLine("Generated: ${sdf.format(Date())}")
        sb.appendLine("Storage: ${_sizeBytes.value} / $MAX_TOTAL_BYTES bytes")
        sb.appendLine("Entries: ${_entries.value.size} (deduplicated)")
        sb.appendLine()
        val list = _entries.value
        if (list.isEmpty()) {
            sb.appendLine("No warnings, errors, or crashes recorded.")
        } else {
            list.sortedByDescending { it.lastSeenMs }.forEachIndexed { idx, entry ->
                sb.appendLine("--- #${idx + 1} [${entry.level.name}] ${entry.tag} (x${entry.count}) ---")
                sb.appendLine("First: ${sdf.format(Date(entry.firstSeenMs))}")
                sb.appendLine("Last:  ${sdf.format(Date(entry.lastSeenMs))}")
                sb.appendLine("Message: ${entry.message}")
                if (entry.stackTrace.isNotBlank()) {
                    sb.appendLine("Stack:")
                    sb.appendLine(entry.stackTrace)
                }
                sb.appendLine()
            }
        }
        return sb.toString()
    }

    internal fun mergeEntry(
        current: List<DiagnosticLogEntry>,
        level: LogLevel,
        tag: String,
        message: String,
        stackTrace: String,
        now: Long
    ): List<DiagnosticLogEntry> {
        val firstLine = stackTrace.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
        val signature = "${level.name}|$tag|$message|$firstLine"
        val existingIdx = current.indexOfFirst { it.signature == signature }
        return if (existingIdx >= 0) {
            current.toMutableList().apply {
                val old = this[existingIdx]
                this[existingIdx] = old.copy(
                    count = old.count + 1,
                    lastSeenMs = now,
                    stackTrace = if (stackTrace.isNotBlank()) stackTrace else old.stackTrace
                )
            }
        } else {
            current + DiagnosticLogEntry(
                signature = signature,
                level = level,
                tag = tag,
                message = message,
                stackTrace = stackTrace,
                count = 1,
                firstSeenMs = now,
                lastSeenMs = now
            )
        }
    }

    private fun persistTrimmed(entries: List<DiagnosticLogEntry>): ByteArray {
        val ordered = entries.sortedBy { it.lastSeenMs }.toMutableList()
        var bytes = encodeJson(ordered).toByteArray(Charsets.UTF_8)
        while (bytes.size > MAX_TOTAL_BYTES && ordered.isNotEmpty()) {
            ordered.removeAt(0)
            bytes = encodeJson(ordered).toByteArray(Charsets.UTF_8)
        }
        runCatching {
            val file = logFile()
            file.writeBytes(bytes)
        }
        return bytes
    }

    private fun encodeJson(entries: List<DiagnosticLogEntry>): String {
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("signature", e.signature)
                    put("level", e.level.name)
                    put("tag", e.tag)
                    put("message", e.message)
                    put("stackTrace", e.stackTrace)
                    put("count", e.count)
                    put("firstSeenMs", e.firstSeenMs)
                    put("lastSeenMs", e.lastSeenMs)
                }
            )
        }
        return arr.toString()
    }

    private fun parseJson(raw: String): List<DiagnosticLogEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val level = runCatching { LogLevel.valueOf(o.optString("level", "ERROR")) }
                    .getOrDefault(LogLevel.ERROR)
                DiagnosticLogEntry(
                    signature = o.optString("signature"),
                    level = level,
                    tag = o.optString("tag"),
                    message = o.optString("message"),
                    stackTrace = o.optString("stackTrace"),
                    count = o.optInt("count", 1).coerceAtLeast(1),
                    firstSeenMs = o.optLong("firstSeenMs", 0L),
                    lastSeenMs = o.optLong("lastSeenMs", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun sanitize(input: String): String {
        // Guard against accidental token/key leakage in exception messages.
        return input
            .replace(Regex("AIza[0-9A-Za-z_\\-]{20,}"), "[REDACTED_KEY]")
            .replace(Regex("(?i)(password|token|secret|api[_-]?key)=\\S+"), "$1=[REDACTED]")
    }

    companion object {
        const val MAX_TOTAL_BYTES = 500 * 1024 // 500 KB strict cap
    }
}
