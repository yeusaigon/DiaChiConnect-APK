package vn.connectopen.diachi.data

import android.content.Context
import org.json.JSONObject
import vn.connectopen.diachi.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.util.zip.GZIPInputStream
import javax.net.ssl.SSLException

data class AppReleaseUpdate(
    val currentVersion: String,
    val latestVersion: String,
    val releaseNotes: String,
    val downloadUrl: String
)

sealed class UpdateCheckOutcome {
    data class UpdateAvailable(val update: AppReleaseUpdate) : UpdateCheckOutcome()
    data object UpToDate : UpdateCheckOutcome()
    data class Error(val reason: String) : UpdateCheckOutcome()
}

/**
 * Connect Open GitHub Releases updater targeting yeusaigon/DiaChiConnect-APK.
 * Strictly disabled on Google Play flavor (`BuildConfig.ENABLE_GITHUB_UPDATES == false`).
 */
object GitHubUpdateChecker {

    private const val REPO_URL = "https://github.com/yeusaigon/DiaChiConnect-APK"
    private const val RELEASES_API =
        "https://api.github.com/repos/yeusaigon/DiaChiConnect-APK/releases/latest"
    const val RELEASES_HTML = "$REPO_URL/releases"
    private const val RELEASES_LATEST_WEB = "$REPO_URL/releases/latest"
    private const val DATA_MANIFEST_URL =
        "https://raw.githubusercontent.com/yeusaigon/DiaChiConnect-APK/main/data/data_manifest.json"
    private const val EXPANDED_ASSETS_PREFIX = "$REPO_URL/releases/expanded_assets/"
    private const val TIMEOUT_MS = 10_000

    /**
     * Checks `data_manifest.json` on GitHub and atomically hot-swaps the SQLite DB if newer.
     * Strictly disabled on Google Play flavor (`BuildConfig.ENABLE_GITHUB_UPDATES == false`).
     */
    fun syncDataOtaIfNeeded(
        context: Context,
        dbHelper: AdminDatabaseHelper,
        currentDbVersion: String
    ): DataSyncOutcome {
        if (!BuildConfig.ENABLE_GITHUB_UPDATES) {
            return DataSyncOutcome.UpToDate(currentDbVersion)
        }
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(DATA_MANIFEST_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "DiaChiConnect/${BuildConfig.VERSION_NAME} (Android)")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return DataSyncOutcome.Error("GitHub HTTP $code")
            }
            val manifestBody = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val manifest = parseDataManifestJson(manifestBody, currentDbVersion)
                ?: return DataSyncOutcome.UpToDate(currentDbVersion)

            val tempDb = File(context.cacheDir, "diachi_ota_tmp.db")
            downloadDatabasePayload(manifest.dbDownloadUrl, tempDb)
            val newMeta = dbHelper.installVerifiedOtaDatabase(
                tempDbFile = tempDb,
                expectedSha256 = manifest.sha256,
                expectedVersion = manifest.dbVersion
            )
            DataSyncOutcome.Updated(newMeta = newMeta, notes = manifest.notes)
        } catch (e: Exception) {
            DataSyncOutcome.Error(e.message ?: describeNetworkError(e))
        } finally {
            conn?.disconnect()
        }
    }

    private fun downloadDatabasePayload(urlStr: String, targetFile: File) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "DiaChiConnect/${BuildConfig.VERSION_NAME} (Android)")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            val isGzip = urlStr.endsWith(".gz", ignoreCase = true)
            val rawStream = if (isGzip) GZIPInputStream(conn.inputStream) else conn.inputStream
            rawStream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output, bufferSize = 32_768)
                }
            }
        } finally {
            conn?.disconnect()
        }
    }

    fun parseDataManifestJson(jsonText: String, currentDbVersion: String): DataManifestInfo? {
        return try {
            val root = JSONObject(jsonText)
            val latestVer = root.optString("db_version").trim()
            val url = root.optString("db_url").trim()
            if (latestVer.isEmpty() || url.isEmpty()) return null
            if (latestVer <= currentDbVersion.trim()) return null
            DataManifestInfo(
                dbVersion = latestVer,
                lawDate = root.optString("law_date", "20/09/2026"),
                dbDownloadUrl = url,
                sha256 = root.optString("sha256", ""),
                sizeBytes = root.optLong("size_bytes", 0L),
                notes = root.optString("notes", "")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun checkLatestOutcome(currentVersion: String): UpdateCheckOutcome {
        if (!BuildConfig.ENABLE_GITHUB_UPDATES) {
            return UpdateCheckOutcome.UpToDate
        }
        val cleanCurrent = normalizeVersion(currentVersion)
        val apiOutcome = fetchViaApi(currentVersion)
        if (apiOutcome !is UpdateCheckOutcome.Error) {
            return apiOutcome
        }
        val webOutcome = fetchViaWebRedirect(cleanCurrent)
        return if (webOutcome !is UpdateCheckOutcome.Error) webOutcome else apiOutcome
    }

    private fun fetchViaApi(currentVersion: String): UpdateCheckOutcome {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(RELEASES_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                useCaches = false
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "DiaChiConnect/$currentVersion (Android)")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return UpdateCheckOutcome.Error("GitHub HTTP $code")
            }
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val parsed = parseReleaseJson(body, currentVersion)
            if (parsed != null) UpdateCheckOutcome.UpdateAvailable(parsed) else UpdateCheckOutcome.UpToDate
        } catch (e: Exception) {
            UpdateCheckOutcome.Error(describeNetworkError(e))
        } finally {
            conn?.disconnect()
        }
    }

    private fun fetchViaWebRedirect(cleanCurrent: String): UpdateCheckOutcome {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(RELEASES_LATEST_WEB).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "DiaChiConnect/$cleanCurrent (Android)")
            }
            val code = conn.responseCode
            val location = conn.getHeaderField("Location").orEmpty()
            val rawTag = extractTagFromLocationUrl(location)
                ?: return UpdateCheckOutcome.Error("HTTP $code")
            val cleanLatest = normalizeVersion(rawTag)
            if (!isNewerVersion(cleanLatest, cleanCurrent)) {
                return UpdateCheckOutcome.UpToDate
            }
            val apkUrl = fetchApkUrlFromExpandedAssets(rawTag, cleanCurrent)
                ?: "$REPO_URL/releases/tag/$rawTag"
            UpdateCheckOutcome.UpdateAvailable(
                AppReleaseUpdate(
                    currentVersion = cleanCurrent,
                    latestVersion = cleanLatest,
                    releaseNotes = "",
                    downloadUrl = apkUrl
                )
            )
        } catch (e: Exception) {
            UpdateCheckOutcome.Error(describeNetworkError(e))
        } finally {
            conn?.disconnect()
        }
    }

    private fun fetchApkUrlFromExpandedAssets(tag: String, currentVersion: String): String? {
        var conn: HttpURLConnection? = null
        return runCatching {
            conn = (URL("$EXPANDED_ASSETS_PREFIX$tag").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("User-Agent", "DiaChiConnect/$currentVersion (Android)")
            }
            if (conn!!.responseCode !in 200..299) return@runCatching null
            val html = conn!!.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            extractApkUrlFromExpandedAssetsHtml(html)
        }.getOrNull().also {
            conn?.disconnect()
        }
    }

    internal fun extractTagFromLocationUrl(location: String?): String? {
        if (location.isNullOrBlank()) return null
        val marker = "/releases/tag/"
        val idx = location.indexOf(marker)
        if (idx < 0) return null
        return location.substring(idx + marker.length)
            .substringBefore('?')
            .substringBefore('#')
            .substringBefore('/')
            .trim()
            .takeIf { it.isNotEmpty() }
    }

    internal fun extractApkUrlFromExpandedAssetsHtml(html: String): String? {
        val regex = Regex(
            """/yeusaigon/DiaChiConnect-APK/releases/download/[^"'\s<>]+\.apk""",
            RegexOption.IGNORE_CASE
        )
        val match = regex.find(html)?.value ?: return null
        return "https://github.com$match"
    }

    private fun describeNetworkError(e: Exception): String = when (e) {
        is UnknownHostException -> "Offline"
        is SocketTimeoutException -> "Timeout"
        is SSLException -> "SSL"
        else -> e.javaClass.simpleName
    }

    fun parseReleaseJson(jsonText: String, currentVersion: String): AppReleaseUpdate? {
        return try {
            val root = JSONObject(jsonText)
            if (root.optBoolean("draft", false) || root.optBoolean("prerelease", false)) return null
            val rawTag = root.optString("tag_name").trim()
            if (rawTag.isEmpty()) return null
            val cleanLatest = normalizeVersion(rawTag)
            val cleanCurrent = normalizeVersion(currentVersion)
            if (!isNewerVersion(cleanLatest, cleanCurrent)) return null

            var downloadUrl = root.optString("html_url").ifBlank { RELEASES_HTML }
            val assets = root.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    val browserUrl = asset.optString("browser_download_url")
                    if (name.endsWith(".apk", ignoreCase = true) && browserUrl.isNotBlank()) {
                        downloadUrl = browserUrl
                        break
                    }
                }
            }

            AppReleaseUpdate(
                currentVersion = cleanCurrent,
                latestVersion = cleanLatest,
                releaseNotes = cleanReleaseNotes(root.optString("body")),
                downloadUrl = downloadUrl
            )
        } catch (_: Exception) {
            null
        }
    }

    fun normalizeVersion(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V").substringBefore('-')

    fun isNewerVersion(latest: String, current: String): Boolean {
        val lParts = latest.split('.').map { it.toIntOrNull() ?: 0 }
        val cParts = current.split('.').map { it.toIntOrNull() ?: 0 }
        val len = maxOf(lParts.size, cParts.size)
        for (i in 0 until len) {
            val l = lParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }

    fun cleanReleaseNotes(rawBody: String): String {
        if (rawBody.isBlank()) return ""
        val lines = rawBody.lines()
            .map { it.trim() }
            .filter { line ->
                line.isNotEmpty() &&
                    !line.startsWith("#") &&
                    !line.contains("SHA-256", ignoreCase = true) &&
                    !line.contains(".kt") &&
                    !line.contains(".xml")
            }
            .map { line ->
                line.replace(Regex("`[^`]*`"), "")
                    .replace("**", "")
                    .replace(Regex("^[-*•]\\s*"), "• ")
                    .replace(Regex("\\s{2,}"), " ")
                    .trim()
            }
            .filter { it.length > 2 }
            .take(3)
        val joined = lines.joinToString("\n")
        return if (joined.length <= 220) joined else joined.take(217).trimEnd() + "..."
    }
}
