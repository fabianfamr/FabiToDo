package com.fabian.todolist.data.update

import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.fabian.todolist.BuildConfig
import com.fabian.todolist.MainActivity
import com.fabian.todolist.R
import com.fabian.todolist.util.NotificationChannelManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppUpdateManager @Inject constructor(
    private val context: Context
) {
    private val prefs = context.getSharedPreferences("fabitodo_preferences", Context.MODE_PRIVATE)

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val api: GitHubReleaseApi by lazy {
        Retrofit.Builder()
            .baseUrl(GITHUB_API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GitHubReleaseApi::class.java)
    }

    private val _updateState = MutableStateFlow(
        AppUpdateUiState(
            currentVersion = BuildConfig.VERSION_NAME,
            lastCheckedTimestamp = prefs.getLong(KEY_LAST_CHECK_TIME, 0L),
            autoCheckEnabled = prefs.getBoolean(KEY_AUTO_CHECK_ENABLED, true)
        )
    )
    val updateState: StateFlow<AppUpdateUiState> = _updateState.asStateFlow()

    fun setAutoCheckEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_CHECK_ENABLED, enabled).apply()
        _updateState.value = _updateState.value.copy(autoCheckEnabled = enabled)
    }

    fun isAutoCheckEnabled(): Boolean {
        return prefs.getBoolean(KEY_AUTO_CHECK_ENABLED, true)
    }

    suspend fun checkForUpdates(notifyIfAvailable: Boolean = false): AppUpdateUiState =
        withContext(Dispatchers.IO) {
            _updateState.value = _updateState.value.copy(
                status = UpdateStatus.CHECKING,
                errorDetail = null
            )

            val now = System.currentTimeMillis()
            try {
                val releasesResponse = api.getReleases(GITHUB_OWNER, GITHUB_REPO)
                val releaseList = if (releasesResponse.isSuccessful) {
                    releasesResponse.body().orEmpty()
                        .filter { !it.draft }
                        .map { it.toDomain() }
                } else {
                    emptyList()
                }

                val latestResponse = api.getLatestRelease(GITHUB_OWNER, GITHUB_REPO)
                if (!latestResponse.isSuccessful) {
                    if (latestResponse.code() == 404) {
                        val fallbackLatest = releaseList.firstOrNull { !it.isPrerelease }
                        if (fallbackLatest != null) {
                            return@withContext resolveReleaseComparison(fallbackLatest, releaseList, now, notifyIfAvailable)
                        }
                        prefs.edit().putLong(KEY_LAST_CHECK_TIME, now).apply()
                        val state = _updateState.value.copy(
                            status = UpdateStatus.NO_RELEASES_PUBLISHED,
                            remoteReleases = releaseList,
                            lastCheckedTimestamp = now,
                            errorDetail = null
                        )
                        _updateState.value = state
                        return@withContext state
                    }
                    val state = _updateState.value.copy(
                        status = UpdateStatus.NETWORK_ERROR,
                        lastCheckedTimestamp = now,
                        errorDetail = "HTTP ${latestResponse.code()}"
                    )
                    _updateState.value = state
                    return@withContext state
                }

                val latestDto = latestResponse.body()
                if (latestDto == null) {
                    val state = _updateState.value.copy(
                        status = UpdateStatus.NO_RELEASES_PUBLISHED,
                        remoteReleases = releaseList,
                        lastCheckedTimestamp = now
                    )
                    _updateState.value = state
                    return@withContext state
                }

                val latest = latestDto.toDomain()
                val combinedReleases = if (releaseList.isNotEmpty()) releaseList else listOf(latest)
                return@withContext resolveReleaseComparison(latest, combinedReleases, now, notifyIfAvailable)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                val state = _updateState.value.copy(
                    status = UpdateStatus.NETWORK_ERROR,
                    errorDetail = e.localizedMessage
                )
                _updateState.value = state
                return@withContext state
            }
        }

    private fun resolveReleaseComparison(
        latest: AppReleaseInfo,
        allReleases: List<AppReleaseInfo>,
        checkedAt: Long,
        notifyIfAvailable: Boolean
    ): AppUpdateUiState {
        prefs.edit().putLong(KEY_LAST_CHECK_TIME, checkedAt).apply()
        val isNewer = VersionComparator.isNewer(latest.versionName, BuildConfig.VERSION_NAME)
        val status = if (isNewer) UpdateStatus.UPDATE_AVAILABLE else UpdateStatus.UP_TO_DATE

        if (isNewer && notifyIfAvailable) {
            val lastNotified = prefs.getString(KEY_LAST_NOTIFIED_VERSION, null)
            if (lastNotified != latest.versionName) {
                postUpdateNotification(latest)
                prefs.edit().putString(KEY_LAST_NOTIFIED_VERSION, latest.versionName).apply()
            }
        }

        val state = _updateState.value.copy(
            status = status,
            latestRelease = latest,
            remoteReleases = allReleases,
            lastCheckedTimestamp = checkedAt,
            errorDetail = null
        )
        _updateState.value = state
        return state
    }

    private fun postUpdateNotification(release: AppReleaseInfo) {
        NotificationChannelManager.ensureAllChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_OPEN_UPDATES
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            UPDATE_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = context.getString(R.string.updates_notification_title, release.versionName)
        val body = release.releaseNotes.lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            ?.take(140)
            ?: context.getString(R.string.updates_notification_body)

        val notification = NotificationCompat.Builder(context, NotificationChannelManager.CHANNEL_UPDATES)
            .setSmallIcon(R.drawable.ic_notification_checkmark)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationChannelManager.notifySafely(context, UPDATE_NOTIFICATION_ID, notification)
    }

    fun openReleaseDownload(context: Context, release: AppReleaseInfo?): Boolean {
        val targetUrl = release?.apkDownloadUrl ?: release?.htmlUrl ?: RELEASES_WEB_URL
        return try {
            val intent = Intent(Intent.ACTION_VIEW, targetUrl.toUri()).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun openReleasesPage(context: Context): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, RELEASES_WEB_URL.toUri()).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun shouldShowWhatsNewPrompt(): Boolean {
        val seenVersion = prefs.getString(KEY_LAST_SEEN_CHANGELOG_VERSION, null)
        return seenVersion != BuildConfig.VERSION_NAME
    }

    fun markWhatsNewSeen() {
        prefs.edit().putString(KEY_LAST_SEEN_CHANGELOG_VERSION, BuildConfig.VERSION_NAME).apply()
    }

    private fun GitHubReleaseDto.toDomain(): AppReleaseInfo {
        val apkAsset = assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
        val normalizedVersion = VersionComparator.normalize(tagName).ifBlank { tagName }
        return AppReleaseInfo(
            versionName = normalizedVersion,
            title = name?.takeIf { it.isNotBlank() } ?: "v$normalizedVersion",
            releaseNotes = body?.trim().orEmpty(),
            htmlUrl = htmlUrl,
            apkDownloadUrl = apkAsset?.browserDownloadUrl,
            apkSizeBytes = apkAsset?.sizeBytes,
            publishedAt = publishedAt?.substringBefore("T"),
            isPrerelease = prerelease
        )
    }

    companion object {
        const val GITHUB_OWNER = "fabianfamr"
        const val GITHUB_REPO = "FabiToDo"
        const val GITHUB_API_BASE_URL = "https://api.github.com/"
        const val RELEASES_WEB_URL = "https://github.com/fabianfamr/FabiToDo/releases"
        private const val UPDATE_NOTIFICATION_ID = 4202
        private const val KEY_LAST_CHECK_TIME = "last_update_check_time"
        private const val KEY_AUTO_CHECK_ENABLED = "auto_update_check_enabled"
        private const val KEY_LAST_NOTIFIED_VERSION = "last_notified_update_version"
        private const val KEY_LAST_SEEN_CHANGELOG_VERSION = "last_seen_changelog_version"
    }
}
