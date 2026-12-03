package com.fabian.todolist.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fabian.todolist.R
import com.fabian.todolist.data.changelog.ChangeCategory
import com.fabian.todolist.data.changelog.ChangelogChange
import com.fabian.todolist.data.changelog.ChangelogEntry
import com.fabian.todolist.data.changelog.ChangelogRepository
import com.fabian.todolist.data.update.AppReleaseInfo
import com.fabian.todolist.ui.components.settings.SettingsSubmenuScaffold
import com.fabian.todolist.ui.theme.AppColors

@Composable
fun ChangelogScreen(
    settingsViewModel: SettingsViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val updateState by settingsViewModel.updateState.collectAsStateWithLifecycle()
    val entries = remember { ChangelogRepository.getEntries() }
    var selectedCategory by rememberSaveable { mutableStateOf<ChangeCategory?>(null) }

    LaunchedEffect(Unit) {
        settingsViewModel.markWhatsNewSeen()
    }

    SettingsSubmenuScaffold(
        title = stringResource(R.string.changelog_screen_title),
        onBack = onBackClick,
        modifier = modifier
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "changelog_subtitle") {
                Text(
                    text = stringResource(R.string.changelog_screen_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item(key = "changelog_filters") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text(stringResource(R.string.changelog_filter_all)) },
                            modifier = Modifier.testTag("changelog_filter_all")
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedCategory == ChangeCategory.NEW,
                            onClick = {
                                selectedCategory = if (selectedCategory == ChangeCategory.NEW) null else ChangeCategory.NEW
                            },
                            label = { Text(stringResource(R.string.changelog_category_new)) },
                            modifier = Modifier.testTag("changelog_filter_new")
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedCategory == ChangeCategory.IMPROVED,
                            onClick = {
                                selectedCategory = if (selectedCategory == ChangeCategory.IMPROVED) null else ChangeCategory.IMPROVED
                            },
                            label = { Text(stringResource(R.string.changelog_category_improved)) },
                            modifier = Modifier.testTag("changelog_filter_improved")
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedCategory == ChangeCategory.FIXED,
                            onClick = {
                                selectedCategory = if (selectedCategory == ChangeCategory.FIXED) null else ChangeCategory.FIXED
                            },
                            label = { Text(stringResource(R.string.changelog_category_fixed)) },
                            modifier = Modifier.testTag("changelog_filter_fixed")
                        )
                    }
                }
            }

            items(entries, key = { "local_${it.version}" }) { entry ->
                val visibleChanges = remember(entry, selectedCategory) {
                    if (selectedCategory == null) entry.changes
                    else entry.changes.filter { it.category == selectedCategory }
                }
                if (visibleChanges.isNotEmpty()) {
                    ChangelogEntryCard(
                        entry = entry,
                        changes = visibleChanges
                    )
                }
            }

            if (updateState.remoteReleases.isNotEmpty()) {
                item(key = "remote_releases_header") {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = stringResource(R.string.changelog_remote_section_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.changelog_remote_section_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(updateState.remoteReleases, key = { "remote_${it.versionName}" }) { release ->
                    RemoteReleaseNotesCard(
                        release = release,
                        onOpenInBrowser = { openReleaseUrl(context, release.htmlUrl) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChangelogEntryCard(
    entry: ChangelogEntry,
    changes: List<ChangelogChange>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (entry.isCurrent) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.22f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (entry.isCurrent) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (entry.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = "v${entry.version}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = if (entry.isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    if (entry.isCurrent) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.changelog_current_badge),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Text(
                    text = entry.date,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = stringResource(entry.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                changes.forEach { change ->
                    val badgeLabel: String
                    val badgeColor: Color
                    val badgeIcon = when (change.category) {
                        ChangeCategory.NEW -> {
                            badgeLabel = stringResource(R.string.changelog_category_new)
                            badgeColor = AppColors.SettingsUpdates
                            Icons.Rounded.NewReleases
                        }
                        ChangeCategory.IMPROVED -> {
                            badgeLabel = stringResource(R.string.changelog_category_improved)
                            badgeColor = MaterialTheme.colorScheme.primary
                            Icons.Rounded.AutoFixHigh
                        }
                        ChangeCategory.FIXED -> {
                            badgeLabel = stringResource(R.string.changelog_category_fixed)
                            badgeColor = AppColors.Success
                            Icons.Rounded.Build
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(24.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(badgeColor.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = null,
                                tint = badgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                            Text(
                                text = stringResource(change.descriptionRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteReleaseNotesCard(
    release: AppReleaseInfo,
    onOpenInBrowser: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = release.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                release.publishedAt?.let { date ->
                    Text(
                        text = date,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (release.releaseNotes.isNotBlank()) {
                Text(
                    text = release.releaseNotes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            TextButton(
                onClick = onOpenInBrowser,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = stringResource(R.string.changelog_open_github_release),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun openReleaseUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            context.getString(R.string.updates_no_browser_error),
            Toast.LENGTH_SHORT
        ).show()
    }
}
