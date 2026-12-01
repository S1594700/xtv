package com.github.avbox.osc.ui.page

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.content.FileProvider
import com.github.avbox.osc.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DIAGNOSTICS_TAIL_CHARS = 512_000

private fun logFiles(context: Context): List<File> {
    val external = context.getExternalFilesDir("logs")
    val internal = context.filesDir
    val candidates = listOfNotNull(
        external?.let { File(it, "preload_debug.log") },
        external?.let { File(it, "preload_debug.log.1") },
        File(internal, "preload_debug.log"),
        File(internal, "preload_debug.log.1"),
    ).filter { it.exists() && it.length() > 0L }
    // 内外目录内容相同，有外部文件时只取外部，避免重复
    val externalFiles = candidates.filter { external != null && it.parentFile == external }
    return if (externalFiles.isNotEmpty()) externalFiles else candidates
}

private fun tail(file: File, maxChars: Int): String {
    val text = runCatching { file.readText() }.getOrDefault("")
    return if (text.length <= maxChars) text else text.substring(text.length - maxChars)
}

fun buildDiagnosticsFile(context: Context): File {
    val dir = File(context.cacheDir, "diagnostics").apply { mkdirs() }
    val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
    val file = File(dir, "xtv-diagnostics-$stamp.txt")
    val header = buildString {
        appendLine("===== Xtv 诊断日志 =====")
        appendLine("时间: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}")
        appendLine("版本: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        appendLine("包名: ${context.packageName}")
        appendLine("设备: ${Build.MANUFACTURER} ${Build.MODEL}")
        appendLine("系统: Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        appendLine()
    }
    val logs = logFiles(context)
    val body = if (logs.isEmpty()) {
        "（暂无日志文件）\n"
    } else {
        logs.joinToString(separator = "\n") { file ->
            "----- ${file.absolutePath} -----\n" + tail(file, DIAGNOSTICS_TAIL_CHARS / logs.size)
        }
    }
    file.writeText(header + body)
    return file
}

fun shareDiagnostics(context: Context) {
    val file = buildDiagnosticsFile(context)
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, file.name)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, file.name)
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    Handler(Looper.getMainLooper()).post {
        runCatching { context.startActivity(chooser) }
    }
}
