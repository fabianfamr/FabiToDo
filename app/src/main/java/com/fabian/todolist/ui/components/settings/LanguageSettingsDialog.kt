package com.fabian.todolist.ui.components.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fabian.todolist.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSettingsDialog(
    currentLang: String,
    onSaveLang: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val languagesList = listOf(
        "system" to (R.string.lang_system to "AUTO"),
        "es" to (null to "ES"),
        "en" to (null to "EN"),
        "pt" to (null to "PT"),
        "fr" to (null to "FR"),
        "de" to (null to "DE"),
        "it" to (null to "IT"),
        "ca" to (null to "CA"),
        "gl" to (null to "GL"),
        "eu" to (null to "EU"),
        "nl" to (null to "NL"),
        "pl" to (null to "PL"),
        "ru" to (null to "RU"),
        "tr" to (null to "TR"),
        "ar" to (null to "AR"),
        "zh" to (null to "ZH"),
        "ja" to (null to "JA")
    )

    SettingsSubmenuScaffold(
        title = stringResource(R.string.app_language),
        onBack = onDismiss
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item(key = "lang_header") {
                Column(modifier = Modifier.padding(bottom = 10.dp)) {
                    Text(
                        text = stringResource(R.string.app_language),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.settings_language_desc_detailed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            itemsIndexed(languagesList, key = { _, item -> item.first }) { index, (code, pair) ->
                val (rawResString, isoBadge) = pair
                val localeLabel = when (code) {
                    "es" -> "Español"
                    "en" -> "English"
                    "pt" -> "Português"
                    "fr" -> "Français"
                    "de" -> "Deutsch"
                    "it" -> "Italiano"
                    "ca" -> "Català"
                    "gl" -> "Galego"
                    "eu" -> "Euskara"
                    "nl" -> "Nederlands"
                    "pl" -> "Polski"
                    "ru" -> "Русский"
                    "tr" -> "Türkçe"
                    "ar" -> "العربية"
                    "zh" -> "中文"
                    "ja" -> "日本語"
                    else -> stringResource(rawResString ?: R.string.lang_system)
                }

                val localizedSubtitle = when (code) {
                    "es" -> stringResource(R.string.lang_es_sub)
                    "en" -> stringResource(R.string.lang_en_sub)
                    "pt" -> stringResource(R.string.lang_pt_sub)
                    "fr" -> stringResource(R.string.lang_fr_sub)
                    "de" -> stringResource(R.string.lang_de_sub)
                    "it" -> stringResource(R.string.lang_it_sub)
                    "ca" -> stringResource(R.string.lang_ca_sub)
                    "gl" -> stringResource(R.string.lang_gl_sub)
                    "eu" -> stringResource(R.string.lang_eu_sub)
                    "nl" -> stringResource(R.string.lang_nl_sub)
                    "pl" -> stringResource(R.string.lang_pl_sub)
                    "ru" -> stringResource(R.string.lang_ru_sub)
                    "tr" -> stringResource(R.string.lang_tr_sub)
                    "ar" -> stringResource(R.string.lang_ar_sub)
                    "zh" -> stringResource(R.string.lang_zh_sub)
                    "ja" -> stringResource(R.string.lang_ja_sub)
                    else -> stringResource(R.string.lang_system_sub)
                }

                val isSelected = currentLang == code
                val shape = expressiveItemShape(index = index, count = languagesList.size)

                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    animationSpec = tween(150),
                    label = "lang_bg"
                )

                val borderColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable { onSaveLang(code) }
                        .testTag("language_option_$code"),
                    shape = shape,
                    colors = CardDefaults.cardColors(containerColor = containerColor),
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (code == "system") {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = isoBadge,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = localeLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = localizedSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = stringResource(R.string.desc_selected),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
