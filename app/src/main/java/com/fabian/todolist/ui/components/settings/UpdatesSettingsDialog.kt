package com.fabian.todolist.ui.components.settings

import android.text.format.Formatter
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fabian.todolist.R
import com.fabian.todolist.data.update.UpdateStatus
import com.fabian.todolist.ui.SettingsViewModel
import com.fabian.todolist.ui.theme.AppColors
import java.text.DateFormat
import java.util.Date

@Composable
fun UpdatesSettingsDialog(
    settingsViewModel: SettingsViewModel,
    onOpenChangelog: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val updateState by settingsViewModel.updateState.collectAsStateWithLifecycle()

    val lastCheckedFormatted = remember(updateState.lastCheckedTimestamp) {
        if (updateState.lastCheckedTimestamp > 0L) {
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                .format(Date(updateState.lastCheckedTimestamp))
        } else {
            null
        }
    }

    val statusColor = when (updateState.status) {
        UpdateStatus.UPDATE_AVAILABLE -> AppColors.SettingsUpdates
        UpdateStatus.UP_TO_DATE -> AppColors.Success
        UpdateStatus.NETWORK_ERROR -> MaterialTheme.colorScheme.error
        UpdateStatus.NO_RELEASES_PUBLISHED -> MaterialTheme.colorScheme.secondary
        UpdateStatus.CHECKING, UpdateStatus.IDLE -> MaterialTheme.colorScheme.primary
    }

    val statusIcon = when (updateState.status) {
        UpdateStatus.UPDATE_AVAILABLE -> Icons.Rounded.SystemUpdate
        UpdateStatus.UP_TO_DATE -> Icons.Rounded.CheckCircle
        UpdateStatus.NETWORK_ERROR -> Icons.Rounded.CloudOff
        UpdateStatus.NO_RELEASES_PUBLISHED -> Icons.Rounded.CloudDone
        UpdateStatus.CHECKING, UpdateStatus.IDLE -> Icons.Rounded.Update
    }

    val statusTitle = when (updateState.status) {
        UpdateStatus.CHECKING -> stringResource(R.string.updates_checking_label)
        UpdateStatus.UP_TO_DATE -> stringResource(R.string.updates_status_up_to_date)
        UpdateStatus.UPDATE_AVAILABLE -> stringResource(
            R.string.updates_status_available,
            updateState.latestRelease?.versionName ?: ""
        )
        UpdateStatus.NO_RELEASES_PUBLISHED -> stringResource(R.string.updates_status_no_releases)
        UpdateStatus.NETWORK_ERROR -> stringResource(R.string.updates_status_error)
        UpdateStatus.IDLE -> stringResource(R.string.settings_updates_title)
    }

    val statusDescription = when (updateState.status) {
        UpdateStatus.CHECKING -> stringResource(R.string.updates_checking_label)
        UpdateStatus.UP_TO_DATE -> stringResource(R.string.updates_status_up_to_date_desc)
        UpdateStatus.UPDATE_AVAILABLE -> stringResource(R.string.updates_status_available_desc)
        UpdateStatus.NO_RELEASES_PUBLISHED -> stringResource(R.string.updates_status_no_releases_desc)
        UpdateStatus.NETWORK_ERROR -> stringResource(R.string.updates_status_error_desc)
        UpdateStatus.IDLE -> stringResource(R.string.updates_status_idle_desc)
    }

    SettingsSubmenuScaffold(
        title = stringResource(R.string.settings_updates_title),
        onBack = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Status Hero Card
            item(key = "updates_hero") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(statusColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (updateState.status == UpdateStatus.CHECKING) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.5.dp,
                                        color = statusColor
                                    )
                                } else {
                                    Icon(
                                        imageVector = statusIcon,
                                        contentDescription = null,
                                        tint = statusColor,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = statusTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = statusDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.updates_current_version_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "v${updateState.currentVersion}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    text = if (lastCheckedFormatted != null) {
                                        stringResource(R.string.updates_last_checked_label, lastCheckedFormatted)
                                    } else {
                                        stringResource(R.string.updates_last_checked_never)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { settingsViewModel.checkForUpdates(notifyIfAvailable = false) },
                            enabled = updateState.status != UpdateStatus.CHECKING,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("check_updates_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.updates_check_now_btn),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Available Release Card
            item(key = "available_release") {
                val release = updateState.latestRelease
                AnimatedVisibility(
                    visible = updateState.status == UpdateStatus.UPDATE_AVAILABLE && release != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    if (release != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NewReleases,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = release.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    release.publishedAt?.let { dateStr ->
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = dateStr,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                release.apkSizeBytes?.let { sizeBytes ->
                                    val sizeLabel = remember(sizeBytes) {
                                        Formatter.formatShortFileSize(context, sizeBytes)
                                    }
                                    Text(
                                        text = stringResource(R.string.updates_apk_size_format, sizeLabel),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (release.releaseNotes.isNotBlank()) {
                                    Text(
                                        text = stringResource(R.string.updates_release_notes_title),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = release.releaseNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (!settingsViewModel.openReleaseDownload(context)) {
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.updates_no_browser_error),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("download_update_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.updates_download_btn),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Preferences & Actions Segmented Group
            item(key = "updates_options") {
                SettingsExpressiveGroup(modifier = Modifier.fillMaxWidth()) {
                    SettingsExpressiveItem(
                        title = stringResource(R.string.updates_auto_check_title),
                        subtitle = stringResource(R.string.updates_auto_check_desc),
                        icon = Icons.Rounded.Update,
                        iconContainerColor = AppColors.SettingsUpdates,
                        shape = expressiveItemShape(index = 0, count = 3),
                        onClick = {
                            settingsViewModel.setAutoUpdateCheckEnabled(!updateState.autoCheckEnabled)
                        },
                        trailingContent = {
                            Switch(
                                checked = updateState.autoCheckEnabled,
                                onCheckedChange = { settingsViewModel.setAutoUpdateCheckEnabled(it) },
                                modifier = Modifier.testTag("auto_update_switch")
                            )
                        }
                    )

                    SettingsExpressiveItem(
                        title = stringResource(R.string.settings_changelog_title),
                        subtitle = stringResource(R.string.settings_changelog_desc),
                        icon = Icons.Rounded.History,
                        iconContainerColor = AppColors.SettingsChangelog,
                        shape = expressiveItemShape(index = 1, count = 3),
                        onClick = onOpenChangelog,
                        testTag = "open_changelog_from_updates_button"
                    )

                    SettingsExpressiveItem(
                        title = stringResource(R.string.updates_view_releases_btn),
                        subtitle = "github.com/fabianfamr/FabiToDo/releases",
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        iconContainerColor = MaterialTheme.colorScheme.secondary,
                        shape = expressiveItemShape(index = 2, count = 3),
                        onClick = {
                            if (!settingsViewModel.openReleasesPage(context)) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.updates_no_browser_error),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        testTag = "open_github_releases_button"
                    )
                }
            }
        }
    }
}
