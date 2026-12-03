package com.fabian.todolist.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fabian.todolist.BuildConfig
import com.fabian.todolist.R
import com.fabian.todolist.data.update.UpdateStatus
import com.fabian.todolist.ui.components.settings.ExpressiveSectionHeader
import com.fabian.todolist.ui.components.settings.SettingsDialogRouter
import com.fabian.todolist.ui.components.settings.SettingsExpressiveGroup
import com.fabian.todolist.ui.components.settings.SettingsExpressiveItem
import com.fabian.todolist.ui.components.settings.SettingsIntroCard
import com.fabian.todolist.ui.components.settings.expressiveItemShape
import com.fabian.todolist.ui.theme.AppColors

object SettingsDestinations {
    const val NONE = "none"
    const val THEME = "theme"
    const val LANGUAGE = "language"
    const val CATEGORIES = "categories"
    const val ACCOUNT = "account"
    const val BACKUP = "backup"
    const val NOTIFICATIONS = "notifications"
    const val DATETIME_FORMAT = "datetime"
    const val BEHAVIOR = "behavior"
    const val SECURITY = "security"
    const val AI = "ai"
    const val ABOUT = "about"
    const val UPDATES = "updates"
    const val CHANGELOG = "changelog"
    const val QUICK_CONFIG = "quick_config"
}

object SettingsDimens {
    val CardRadiusRoot = RoundedCornerShape(18.dp)
    val CardRadiusLarge = RoundedCornerShape(24.dp)
    val CardRadiusMedium = RoundedCornerShape(20.dp)
    val CardRadiusSmall = RoundedCornerShape(12.dp)
}

private data class SettingsMenuEntry(
    val destination: String,
    val title: String,
    val subtitle: String,
    val synonyms: String,
    val icon: ImageVector,
    val iconColor: Color,
    val badgeText: String? = null,
    val badgeColor: Color = Color.Unspecified,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPreferencesDialog(
    currentAccent: String,
    currentDark: String,
    currentLang: String,
    onSaveAccent: (String) -> Unit,
    onSaveDark: (String) -> Unit,
    onSaveLang: (String) -> Unit,
    viewModel: TaskViewModel,
    settingsViewModel: SettingsViewModel,
    authViewModel: AuthViewModel,
    onNavigateToGoogleLogin: () -> Unit,
    onDismiss: () -> Unit,
    initialDestination: String = SettingsDestinations.NONE
) {
    val categories by settingsViewModel.categories.collectAsStateWithLifecycle()
    val categoryColors by settingsViewModel.categoryColors.collectAsStateWithLifecycle()
    val categoryIcons by settingsViewModel.categoryIcons.collectAsStateWithLifecycle()
    val globalNotificationsEnabled by settingsViewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val updateState by settingsViewModel.updateState.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(initialDestination) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(initialDestination) {
        if (initialDestination != SettingsDestinations.NONE) {
            currentDestination = initialDestination
        }
    }

    val titleAppearance = stringResource(R.string.settings_category_appearance)
    val descAppearance = stringResource(R.string.settings_appearance_desc)
    val synAppearance = stringResource(R.string.synonyms_appearance)

    val titleLang = stringResource(R.string.app_language)
    val descLang = stringResource(R.string.settings_language_desc)
    val synLang = stringResource(R.string.synonyms_language)

    val titleDateTime = stringResource(R.string.settings_datetime_title)
    val descDateTime = stringResource(R.string.settings_datetime_desc)
    val synDateTime = stringResource(R.string.synonyms_datetime)

    val titleBehavior = stringResource(R.string.settings_behavior_title)
    val descBehavior = stringResource(R.string.settings_behavior_desc)
    val synBehavior = stringResource(R.string.synonyms_behavior)

    val titleAI = stringResource(R.string.settings_ai_title)
    val descAI = stringResource(R.string.settings_ai_desc)
    val synAI = stringResource(R.string.synonyms_ai)

    val titleCategories = stringResource(R.string.dialog_task_list_header)
    val descCategories = stringResource(R.string.settings_categories_desc)
    val synCategories = stringResource(R.string.synonyms_categories)

    val titleNotifications = stringResource(R.string.settings_category_notifications)
    val descNotifications = if (globalNotificationsEnabled) {
        stringResource(R.string.desc_active_alert)
    } else {
        stringResource(R.string.desc_inactive_alert)
    }
    val synNotifications = stringResource(R.string.synonyms_notifications)

    val titleSync = stringResource(R.string.backup_restore_title)
    val descSync = stringResource(R.string.settings_sync_desc)
    val synSync = stringResource(R.string.synonyms_sync)

    val titleSecurity = stringResource(R.string.settings_category_security)
    val descSecurity = stringResource(R.string.settings_security_desc)

    val titleAccount = stringResource(R.string.settings_account_title)
    val descAccount = if (currentUser != null) {
        currentUser?.email ?: currentUser?.displayName ?: stringResource(R.string.account_connected_as)
    } else {
        stringResource(R.string.account_not_signed_in)
    }
    val synAccount = stringResource(R.string.synonyms_account)

    val titleAbout = stringResource(R.string.settings_about_title)
    val descAbout = stringResource(R.string.settings_about_desc)

    val titleUpdates = stringResource(R.string.settings_updates_title)
    val descUpdates = stringResource(R.string.settings_updates_desc)
    val synUpdates = stringResource(R.string.synonyms_updates)

    val titleChangelog = stringResource(R.string.settings_changelog_title)
    val descChangelog = stringResource(R.string.settings_changelog_desc)
    val synChangelog = stringResource(R.string.synonyms_changelog)

    val titleQuickConfig = stringResource(R.string.settings_quick_config_title)
    val descQuickConfig = stringResource(R.string.settings_quick_config_desc)
    val synQuickConfig = stringResource(R.string.synonyms_quick_config)

    val hasRemoteUpdate = updateState.status == UpdateStatus.UPDATE_AVAILABLE &&
        updateState.latestRelease != null
    val updatesBadgeText = if (hasRemoteUpdate) {
        stringResource(R.string.updates_badge_available, updateState.latestRelease?.versionName ?: "")
    } else {
        stringResource(R.string.settings_hero_version_chip, BuildConfig.VERSION_NAME)
    }
    val updatesBadgeColor = if (hasRemoteUpdate) AppColors.SettingsUpdates else MaterialTheme.colorScheme.primary

    val accountDisplayTitle = if (currentUser != null) {
        currentUser?.displayName?.ifBlank { null } ?: titleAccount
    } else {
        titleAccount
    }

    val allSearchEntries = remember(
        accountDisplayTitle,
        descAccount,
        descNotifications,
        updatesBadgeText,
        updatesBadgeColor
    ) {
        listOf(
            SettingsMenuEntry(
                destination = SettingsDestinations.ACCOUNT,
                title = accountDisplayTitle,
                subtitle = descAccount,
                synonyms = synAccount,
                icon = Icons.Rounded.AccountCircle,
                iconColor = AppColors.SettingsAccount,
                testTag = "settings_item_account"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.THEME,
                title = titleAppearance,
                subtitle = descAppearance,
                synonyms = synAppearance,
                icon = Icons.Rounded.Palette,
                iconColor = AppColors.SettingsAppearance,
                testTag = "settings_item_appearance"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.LANGUAGE,
                title = titleLang,
                subtitle = descLang,
                synonyms = synLang,
                icon = Icons.Rounded.Language,
                iconColor = AppColors.SettingsLanguage,
                testTag = "settings_item_language"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.DATETIME_FORMAT,
                title = titleDateTime,
                subtitle = descDateTime,
                synonyms = synDateTime,
                icon = Icons.Default.DateRange,
                iconColor = AppColors.SettingsDateTime,
                testTag = "settings_item_datetime"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.BEHAVIOR,
                title = titleBehavior,
                subtitle = descBehavior,
                synonyms = synBehavior,
                icon = Icons.Rounded.TouchApp,
                iconColor = AppColors.SettingsBehavior,
                testTag = "settings_item_behavior"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.AI,
                title = titleAI,
                subtitle = descAI,
                synonyms = synAI,
                icon = Icons.Rounded.AutoAwesome,
                iconColor = AppColors.SettingsAI,
                testTag = "settings_item_ai"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.CATEGORIES,
                title = titleCategories,
                subtitle = descCategories,
                synonyms = synCategories,
                icon = Icons.AutoMirrored.Rounded.List,
                iconColor = AppColors.SettingsCategories,
                testTag = "settings_item_categories"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.NOTIFICATIONS,
                title = titleNotifications,
                subtitle = descNotifications,
                synonyms = synNotifications,
                icon = Icons.Rounded.Notifications,
                iconColor = AppColors.SettingsNotifications,
                testTag = "settings_item_notifications"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.BACKUP,
                title = titleSync,
                subtitle = descSync,
                synonyms = synSync,
                icon = Icons.Filled.CloudSync,
                iconColor = AppColors.SettingsBackup,
                testTag = "settings_item_backup"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.SECURITY,
                title = titleSecurity,
                subtitle = descSecurity,
                synonyms = "security biometrics pin lock wipe encryption privacy",
                icon = Icons.Default.Lock,
                iconColor = AppColors.SettingsSecurity,
                testTag = "settings_item_security"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.UPDATES,
                title = titleUpdates,
                subtitle = descUpdates,
                synonyms = synUpdates,
                icon = Icons.Rounded.SystemUpdate,
                iconColor = AppColors.SettingsUpdates,
                badgeText = updatesBadgeText,
                badgeColor = updatesBadgeColor,
                testTag = "settings_item_updates"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.CHANGELOG,
                title = titleChangelog,
                subtitle = descChangelog,
                synonyms = synChangelog,
                icon = Icons.Rounded.History,
                iconColor = AppColors.SettingsChangelog,
                testTag = "settings_item_changelog"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.QUICK_CONFIG,
                title = titleQuickConfig,
                subtitle = descQuickConfig,
                synonyms = synQuickConfig,
                icon = Icons.Rounded.Tune,
                iconColor = AppColors.SettingsQuickConfig,
                testTag = "settings_item_quick_config"
            ),
            SettingsMenuEntry(
                destination = SettingsDestinations.ABOUT,
                title = titleAbout,
                subtitle = descAbout,
                synonyms = "about version developer license github",
                icon = Icons.Default.Info,
                iconColor = AppColors.Info,
                testTag = "settings_item_about"
            )
        )
    }

    val filteredEntries = remember(searchQuery, allSearchEntries) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else allSearchEntries.filter { entry ->
            entry.title.lowercase().contains(q) ||
                entry.subtitle.lowercase().contains(q) ||
                entry.synonyms.lowercase().contains(q)
        }
    }

    val handleBackNavigation: () -> Unit = {
        if (currentDestination != SettingsDestinations.NONE) {
            currentDestination = SettingsDestinations.NONE
        } else {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = handleBackNavigation,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        BackHandler(enabled = currentDestination != SettingsDestinations.NONE) {
            currentDestination = SettingsDestinations.NONE
        }

        val backdropInteractionSource = remember { MutableInteractionSource() }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    indication = null,
                    interactionSource = backdropInteractionSource
                ) {
                    handleBackNavigation()
                },
            contentAlignment = Alignment.Center
        ) {
            val isTablet = maxWidth >= 600.dp
            val surfaceInteractionSource = remember { MutableInteractionSource() }

            AnimatedContent(
                targetState = currentDestination,
                transitionSpec = {
                    if (targetState != SettingsDestinations.NONE) {
                        (slideInHorizontally { it } + fadeIn()).togetherWith(slideOutHorizontally { -it / 3 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 3 } + fadeIn()).togetherWith(slideOutHorizontally { it } + fadeOut())
                    }.using(SizeTransform(clip = false))
                },
                label = "SettingsTransition"
            ) { dest ->
                if (dest == SettingsDestinations.NONE) {
                    Surface(
                        modifier = (if (isTablet) {
                            Modifier
                                .widthIn(min = 420.dp, max = 660.dp)
                                .fillMaxHeight(0.92f)
                                .clip(RoundedCornerShape(32.dp))
                                .shadow(16.dp, RoundedCornerShape(32.dp))
                        } else {
                            Modifier.fillMaxSize()
                        }).clickable(
                            indication = null,
                            interactionSource = surfaceInteractionSource
                        ) {
                            // Consume inside taps
                        },
                        color = MaterialTheme.colorScheme.background,
                        shape = if (isTablet) RoundedCornerShape(32.dp) else RoundedCornerShape(0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (!isTablet) Modifier.systemBarsPadding() else Modifier.padding(top = 12.dp))
                        ) {
                            // Top Bar
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("settings_close_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.nav_back),
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.settings),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    letterSpacing = (-0.5).sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = "v${BuildConfig.VERSION_NAME}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentPadding = PaddingValues(bottom = 32.dp)
                            ) {
                                // Live Search Bar
                                item(key = "settings_search_bar") {
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        placeholder = {
                                            Text(
                                                text = stringResource(R.string.settings_search_placeholder),
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        trailingIcon = {
                                            if (searchQuery.isNotEmpty()) {
                                                IconButton(
                                                    onClick = { searchQuery = "" },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = stringResource(R.string.desc_clear_search)
                                                    )
                                                }
                                            }
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(
                                            onSearch = { focusManager.clearFocus() }
                                        ),
                                        shape = RoundedCornerShape(28.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                            unfocusedBorderColor = Color.Transparent
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                            .testTag("settings_search_input")
                                    )
                                }

                                if (searchQuery.isNotBlank()) {
                                    item(key = "search_results_section") {
                                        ExpressiveSectionHeader(
                                            title = stringResource(R.string.settings_search_results),
                                            accentColor = MaterialTheme.colorScheme.primary
                                        )
                                        if (filteredEntries.isEmpty()) {
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                                shape = RoundedCornerShape(24.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerLow
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(24.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Search,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(32.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                    Text(
                                                        text = stringResource(R.string.settings_no_results),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = stringResource(R.string.settings_no_results_tips),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        } else {
                                            SettingsExpressiveGroup {
                                                filteredEntries.forEachIndexed { index, entry ->
                                                    SettingsExpressiveItem(
                                                        title = entry.title,
                                                        subtitle = entry.subtitle,
                                                        icon = entry.icon,
                                                        iconContainerColor = entry.iconColor,
                                                        shape = expressiveItemShape(index, filteredEntries.size),
                                                        badgeText = entry.badgeText,
                                                        badgeColor = if (entry.badgeColor == Color.Unspecified) {
                                                            MaterialTheme.colorScheme.primary
                                                        } else {
                                                            entry.badgeColor
                                                        },
                                                        onClick = { currentDestination = entry.destination },
                                                        testTag = entry.testTag
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // Hero Banner
                                    item(key = "hero_banner") {
                                        SettingsIntroCard(
                                            versionName = BuildConfig.VERSION_NAME,
                                            userDisplayName = currentUser?.displayName,
                                            userEmail = currentUser?.email,
                                            userPhotoUrl = currentUser?.photoUrl?.toString(),
                                            updateStatus = updateState.status,
                                            latestRemoteVersion = updateState.latestRelease?.versionName,
                                            onAccountClick = { currentDestination = SettingsDestinations.ACCOUNT },
                                            onVersionClick = { currentDestination = SettingsDestinations.UPDATES },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                        )
                                    }

                                    // Group 0: Account
                                    item(key = "group_account") {
                                        ExpressiveSectionHeader(
                                            title = titleAccount,
                                            accentColor = AppColors.SettingsAccount
                                        )
                                        SettingsExpressiveGroup {
                                            SettingsExpressiveItem(
                                                title = accountDisplayTitle,
                                                subtitle = descAccount,
                                                icon = Icons.Rounded.AccountCircle,
                                                iconContainerColor = AppColors.SettingsAccount,
                                                shape = expressiveItemShape(0, 1),
                                                onClick = { currentDestination = SettingsDestinations.ACCOUNT },
                                                testTag = "settings_item_account"
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }

                                    // Group 1: Personalization
                                    item(key = "group_personalization") {
                                        ExpressiveSectionHeader(
                                            title = stringResource(R.string.settings_section_personalization),
                                            accentColor = AppColors.SettingsAppearance
                                        )
                                        SettingsExpressiveGroup {
                                            SettingsExpressiveItem(
                                                title = titleAppearance,
                                                subtitle = descAppearance,
                                                icon = Icons.Rounded.Palette,
                                                iconContainerColor = AppColors.SettingsAppearance,
                                                shape = expressiveItemShape(0, 4),
                                                onClick = { currentDestination = SettingsDestinations.THEME },
                                                testTag = "settings_item_appearance"
                                            )
                                            SettingsExpressiveItem(
                                                title = titleLang,
                                                subtitle = descLang,
                                                icon = Icons.Rounded.Language,
                                                iconContainerColor = AppColors.SettingsLanguage,
                                                shape = expressiveItemShape(1, 4),
                                                onClick = { currentDestination = SettingsDestinations.LANGUAGE },
                                                testTag = "settings_item_language"
                                            )
                                            SettingsExpressiveItem(
                                                title = titleDateTime,
                                                subtitle = descDateTime,
                                                icon = Icons.Default.DateRange,
                                                iconContainerColor = AppColors.SettingsDateTime,
                                                shape = expressiveItemShape(2, 4),
                                                onClick = { currentDestination = SettingsDestinations.DATETIME_FORMAT },
                                                testTag = "settings_item_datetime"
                                            )
                                            SettingsExpressiveItem(
                                                title = titleBehavior,
                                                subtitle = descBehavior,
                                                icon = Icons.Rounded.TouchApp,
                                                iconContainerColor = AppColors.SettingsBehavior,
                                                shape = expressiveItemShape(3, 4),
                                                onClick = { currentDestination = SettingsDestinations.BEHAVIOR },
                                                testTag = "settings_item_behavior"
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }

                                    // Group 2: Smart Features
                                    item(key = "group_ai") {
                                        ExpressiveSectionHeader(
                                            title = stringResource(R.string.settings_section_ai),
                                            accentColor = AppColors.SettingsAI
                                        )
                                        SettingsExpressiveGroup {
                                            SettingsExpressiveItem(
                                                title = titleAI,
                                                subtitle = descAI,
                                                icon = Icons.Rounded.AutoAwesome,
                                                iconContainerColor = AppColors.SettingsAI,
                                                shape = expressiveItemShape(0, 1),
                                                onClick = { currentDestination = SettingsDestinations.AI },
                                                testTag = "settings_item_ai"
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }

                                    // Group 3: Organization
                                    item(key = "group_organization") {
                                        ExpressiveSectionHeader(
                                            title = stringResource(R.string.settings_section_organization),
                                            accentColor = AppColors.SettingsNotifications
                                        )
                                        SettingsExpressiveGroup {
                                            SettingsExpressiveItem(
                                                title = titleCategories,
                                                subtitle = descCategories,
                                                icon = Icons.AutoMirrored.Rounded.List,
                                                iconContainerColor = AppColors.SettingsCategories,
                                                shape = expressiveItemShape(0, 2),
                                                onClick = { currentDestination = SettingsDestinations.CATEGORIES },
                                                testTag = "settings_item_categories"
                                            )
                                            SettingsExpressiveItem(
                                                title = titleNotifications,
                                                subtitle = descNotifications,
                                                icon = Icons.Rounded.Notifications,
                                                iconContainerColor = AppColors.SettingsNotifications,
                                                shape = expressiveItemShape(1, 2),
                                                onClick = { currentDestination = SettingsDestinations.NOTIFICATIONS },
                                                testTag = "settings_item_notifications"
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }

                                    // Group 4: Backup & Security
                                    item(key = "group_backup_security") {
                                        ExpressiveSectionHeader(
                                            title = stringResource(R.string.settings_section_security),
                                            accentColor = AppColors.SettingsSecurity
                                        )
                                        SettingsExpressiveGroup {
                                            SettingsExpressiveItem(
                                                title = titleSync,
                                                subtitle = descSync,
                                                icon = Icons.Filled.CloudSync,
                                                iconContainerColor = AppColors.SettingsBackup,
                                                shape = expressiveItemShape(0, 2),
                                                onClick = { currentDestination = SettingsDestinations.BACKUP },
                                                testTag = "settings_item_backup"
                                            )
                                            SettingsExpressiveItem(
                                                title = titleSecurity,
                                                subtitle = descSecurity,
                                                icon = Icons.Default.Lock,
                                                iconContainerColor = AppColors.SettingsSecurity,
                                                shape = expressiveItemShape(1, 2),
                                                onClick = { currentDestination = SettingsDestinations.SECURITY },
                                                testTag = "settings_item_security"
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }

                                    // Group 5: System, Updates & QuickConfig
                                    item(key = "group_system_updates") {
                                        ExpressiveSectionHeader(
                                            title = stringResource(R.string.settings_section_system),
                                            accentColor = AppColors.SettingsUpdates
                                        )
                                        SettingsExpressiveGroup {
                                            SettingsExpressiveItem(
                                                title = titleQuickConfig,
                                                subtitle = descQuickConfig,
                                                icon = Icons.Rounded.Tune,
                                                iconContainerColor = AppColors.SettingsQuickConfig,
                                                shape = expressiveItemShape(0, 4),
                                                onClick = { currentDestination = SettingsDestinations.QUICK_CONFIG },
                                                testTag = "settings_item_quick_config"
                                            )
                                            SettingsExpressiveItem(
                                                title = titleUpdates,
                                                subtitle = descUpdates,
                                                icon = Icons.Rounded.SystemUpdate,
                                                iconContainerColor = AppColors.SettingsUpdates,
                                                shape = expressiveItemShape(1, 4),
                                                badgeText = updatesBadgeText,
                                                badgeColor = updatesBadgeColor,
                                                onClick = { currentDestination = SettingsDestinations.UPDATES },
                                                testTag = "settings_item_updates"
                                            )
                                            SettingsExpressiveItem(
                                                title = titleChangelog,
                                                subtitle = descChangelog,
                                                icon = Icons.Rounded.History,
                                                iconContainerColor = AppColors.SettingsChangelog,
                                                shape = expressiveItemShape(2, 4),
                                                onClick = { currentDestination = SettingsDestinations.CHANGELOG },
                                                testTag = "settings_item_changelog"
                                            )
                                            SettingsExpressiveItem(
                                                title = titleAbout,
                                                subtitle = descAbout,
                                                icon = Icons.Default.Info,
                                                iconContainerColor = AppColors.Info,
                                                shape = expressiveItemShape(3, 4),
                                                onClick = { currentDestination = SettingsDestinations.ABOUT },
                                                testTag = "settings_item_about"
                                            )
                                        }
                                    }

                                    // Brand Footer
                                    item(key = "brand_footer") {
                                        Spacer(modifier = Modifier.height(28.dp))
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                                modifier = Modifier.size(28.dp)
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = stringResource(R.string.settings_brand_footer),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f),
                                                modifier = Modifier.padding(horizontal = 24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    SettingsDialogRouter(
                        currentDestination = currentDestination,
                        onDestinationChanged = { currentDestination = it },
                        currentAccent = currentAccent,
                        currentDark = currentDark,
                        onSaveAccent = onSaveAccent,
                        onSaveDark = onSaveDark,
                        currentLang = currentLang,
                        onSaveLang = onSaveLang,
                        viewModel = viewModel,
                        settingsViewModel = settingsViewModel,
                        authViewModel = authViewModel,
                        onNavigateToGoogleLogin = onNavigateToGoogleLogin,
                        categories = categories,
                        categoryColors = categoryColors,
                        categoryIcons = categoryIcons
                    )
                }
            }
        }
    }
}