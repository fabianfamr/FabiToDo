package com.fabian.todolist.data.update

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GitHubAssetDto(
    @Json(name = "name") val name: String,
    @Json(name = "browser_download_url") val browserDownloadUrl: String,
    @Json(name = "size") val sizeBytes: Long = 0L,
    @Json(name = "content_type") val contentType: String? = null
)

@JsonClass(generateAdapter = true)
data class GitHubReleaseDto(
    @Json(name = "tag_name") val tagName: String,
    @Json(name = "name") val name: String? = null,
    @Json(name = "body") val body: String? = null,
    @Json(name = "html_url") val htmlUrl: String,
    @Json(name = "published_at") val publishedAt: String? = null,
    @Json(name = "prerelease") val prerelease: Boolean = false,
    @Json(name = "draft") val draft: Boolean = false,
    @Json(name = "assets") val assets: List<GitHubAssetDto> = emptyList()
)

data class AppReleaseInfo(
    val versionName: String,
    val title: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long?,
    val publishedAt: String?,
    val isPrerelease: Boolean
)

enum class UpdateStatus {
    IDLE,
    CHECKING,
    UP_TO_DATE,
    UPDATE_AVAILABLE,
    NO_RELEASES_PUBLISHED,
    NETWORK_ERROR
}

data class AppUpdateUiState(
    val currentVersion: String,
    val status: UpdateStatus = UpdateStatus.IDLE,
    val latestRelease: AppReleaseInfo? = null,
    val remoteReleases: List<AppReleaseInfo> = emptyList(),
    val lastCheckedTimestamp: Long = 0L,
    val autoCheckEnabled: Boolean = true,
    val errorDetail: String? = null
)

object VersionComparator {
    fun normalize(raw: String): String {
        return raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
            .trim()
    }

    fun compare(candidate: String, current: String): Int {
        val leftParts = normalize(candidate).split(".").map { it.toIntOrNull() ?: 0 }
        val rightParts = normalize(current).split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(leftParts.size, rightParts.size)
        for (i in 0 until maxLen) {
            val l = leftParts.getOrElse(i) { 0 }
            val r = rightParts.getOrElse(i) { 0 }
            if (l != r) return l.compareTo(r)
        }
        return 0
    }

    fun isNewer(candidate: String, current: String): Boolean {
        return compare(candidate, current) > 0
    }
}
