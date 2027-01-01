package app.logy

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption

data class UpdateInfo(val version: String, val downloadUrl: String, val sizeBytes: Long)

object UpdateManager {
    private const val LATEST_RELEASE = "https://api.github.com/repos/arulmr/logy/releases/latest"

    suspend fun check(context: Context): UpdateInfo? = withContext(Dispatchers.IO) {
        val connection = open(LATEST_RELEASE)
        try {
            val json = connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
            val tag = json.getString("tag_name").removePrefix("v")
            val current = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0"
            if (!isNewer(tag, current)) return@withContext null
            val assets = json.getJSONArray("assets")
            for (index in 0 until assets.length()) {
                val asset = assets.getJSONObject(index)
                if (asset.getString("name").endsWith(".apk", true)) {
                    return@withContext UpdateInfo(tag, asset.getString("browser_download_url"), asset.optLong("size"))
                }
            }
            null
        } finally {
            connection.disconnect()
        }
    }

    suspend fun download(context: Context, update: UpdateInfo, onProgress: suspend (Int?) -> Unit): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "updates").apply { mkdirs() }
        val destination = File(directory, "Logy-v${update.version}.apk")
        val partial = File.createTempFile("logy-", ".part", directory)
        try {
            val connection = open(update.downloadUrl)
            try {
                val totalBytes = update.sizeBytes.takeIf { it > 0 } ?: connection.contentLengthLong
                var copied = 0L
                var progress = if (totalBytes > 0) 0 else null
                onProgress(progress)
                connection.inputStream.use { input ->
                    partial.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            coroutineContext.ensureActive()
                            val count = input.read(buffer)
                            if (count == -1) break
                            output.write(buffer, 0, count)
                            copied += count
                            if (totalBytes > 0) {
                                val percent = ((copied.toDouble() / totalBytes) * 100).toInt().coerceAtMost(99)
                                if (percent != progress) {
                                    progress = percent
                                    onProgress(percent)
                                }
                            }
                        }
                    }
                }
                check(copied > 0) { "GitHub returned an empty APK." }
                check(totalBytes <= 0 || copied == totalBytes) { "The APK download was incomplete." }
                coroutineContext.ensureActive()
                Files.move(partial.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING)
                destination
            } finally {
                connection.disconnect()
            }
        } finally {
            partial.delete()
        }
    }

    fun install(context: Context, apk: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        context.startActivity(Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    private fun open(url: String): HttpURLConnection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        instanceFollowRedirects = true
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("User-Agent", "Logy-Android")
        try {
            val status = responseCode
            check(status in 200..299) { "GitHub update request failed ($status)." }
        } catch (error: Exception) {
            disconnect()
            throw error
        }
    }

    internal fun isNewer(candidate: String, current: String): Boolean {
        val left = candidate.split('.').map { it.toIntOrNull() ?: 0 }
        val right = current.split('.').map { it.toIntOrNull() ?: 0 }
        for (index in 0 until maxOf(left.size, right.size)) {
            val comparison = (left.getOrElse(index) { 0 }).compareTo(right.getOrElse(index) { 0 })
            if (comparison != 0) return comparison > 0
        }
        return false
    }
}
