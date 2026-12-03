package com.fabian.todolist.ui.components.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.fabian.todolist.R
import com.fabian.todolist.data.update.UpdateStatus
import com.fabian.todolist.ui.theme.AppColors

@Composable
fun SettingsIntroCard(
    versionName: String = com.fabian.todolist.BuildConfig.VERSION_NAME,
    userDisplayName: String? = null,
    userEmail: String? = null,
    userPhotoUrl: String? = null,
    updateStatus: UpdateStatus = UpdateStatus.IDLE,
    latestRemoteVersion: String? = null,
    onAccountClick: (() -> Unit)? = null,
    onVersionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isSignedIn = !userDisplayName.isNullOrBlank() || !userEmail.isNullOrBlank()
    val hasUpdate = updateStatus == UpdateStatus.UPDATE_AVAILABLE && !latestRemoteVersion.isNullOrBlank()

    Surface(
        modifier = modifier
            .then(
                if (onAccountClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { onAccountClick() }
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!userPhotoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = userPhotoUrl,
                    contentDescription = stringResource(R.string.content_desc_user_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.tertiary
                                )
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSignedIn) Icons.Rounded.AccountCircle else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = userDisplayName?.takeIf { it.isNotBlank() }
                        ?: stringResource(R.string.settings_app_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = userEmail?.takeIf { it.isNotBlank() }
                        ?: if (isSignedIn) {
                            stringResource(R.string.settings_hero_cloud_active)
                        } else {
                            stringResource(R.string.settings_hero_local_mode)
                        },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                onClick = { onVersionClick?.invoke() },
                enabled = onVersionClick != null,
                shape = CircleShape,
                color = if (hasUpdate) {
                    AppColors.SettingsUpdates.copy(alpha = 0.16f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                },
                modifier = Modifier.testTag("settings_hero_version_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (hasUpdate) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = AppColors.SettingsUpdates,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = if (hasUpdate) {
                            stringResource(R.string.updates_badge_available, latestRemoteVersion ?: versionName)
                        } else {
                            stringResource(R.string.settings_hero_version_chip, versionName)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (hasUpdate) {
                            AppColors.SettingsUpdates
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }
            }
        }
    }
}
