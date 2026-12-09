// File: app/src/main/java/com/quillora/novelwriter/core/update/UpdateChecker.kt
// In-app update engine: checks the GitHub releases feed for a newer Quillora version.

package com.quillora.novelwriter.core.update

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object UpdateChecker {

    @Serializable
    data class ReleaseAsset(
        val name: String = "",
        val browser_download_url: String = "",
        val size: Long = 0,
    )

    @Serializable
    data class Release(
        val tag_name: String = "",
        val name: String = "",
        val body: String = "",
        val draft: Boolean = false,
        val prerelease: Boolean = false,
        val assets: List<ReleaseAsset> = emptyList(),
    )

    data class UpdateInfo(
        val version: String,
        val notes: String,
        val apkUrl: String?,
        val apkSizeBytes: Long,
    )

    private const val RELEASES_URL =
        "https://api.github.com/repos/inkarsty-sudo/Quillora/releases?per_page=10"

    private val json = Json { ignoreUnknownKeys = true }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Returns update info when a published release is newer than [currentVersion],
     * or null when up to date / offline / malformed.
     */
    fun checkForUpdate(currentVersion: String): UpdateInfo? {
        return runCatching {
            val request = Request.Builder()
                .url(RELEASES_URL)
                .header("Accept", "application/vnd.github+json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val payload = response.body?.string() ?: return null
                val releases = json.decodeFromString<List<Release>>(payload)
                val latest = releases
                    .filter { !it.draft }
                    .maxByOrNull { versionRank(it.tag_name) }
                    ?: return null
                if (versionRank(latest.tag_name) <= versionRank(currentVersion)) {
                    return null
                }
                val apk = latest.assets.firstOrNull { it.name.endsWith(".apk") }
                UpdateInfo(
                    version = latest.tag_name.removePrefix("v"),
                    notes = latest.body,
                    apkUrl = apk?.browser_download_url,
                    apkSizeBytes = apk?.size ?: 0L,
                )
            }
        }.getOrNull()
    }

    /** Comparable rank for versions like "v0.0.2-alpha" — stable releases beat prereleases. */
    fun versionRank(version: String): Long {
        val cleaned = version.removePrefix("v").trim()
        val core = cleaned.substringBefore('-')
        val numbers = core.split('.').map { it.toLongOrNull() ?: 0L }
        val major = numbers.getOrElse(0) { 0L }
        val minor = numbers.getOrElse(1) { 0L }
        val patch = numbers.getOrElse(2) { 0L }
        val isRelease = !cleaned.contains('-')
        return ((major * 1_000_000) + (minor * 1_000) + patch) * 10 + if (isRelease) 1 else 0
    }
}
