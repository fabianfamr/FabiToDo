package com.fabian.todolist.data.changelog

import androidx.annotation.StringRes
import com.fabian.todolist.R

enum class ChangeCategory {
    NEW,
    IMPROVED,
    FIXED
}

data class ChangelogChange(
    val category: ChangeCategory,
    @StringRes val descriptionRes: Int
)

data class ChangelogEntry(
    val version: String,
    @StringRes val titleRes: Int,
    val date: String,
    val isCurrent: Boolean = false,
    val changes: List<ChangelogChange>
)

object ChangelogRepository {
    fun getEntries(): List<ChangelogEntry> = listOf(
        ChangelogEntry(
            version = "2.1.0",
            titleRes = R.string.changelog_v210_title,
            date = "2026-12-03",
            isCurrent = true,
            changes = listOf(
                ChangelogChange(ChangeCategory.NEW, R.string.changelog_v210_new_1),
                ChangelogChange(ChangeCategory.NEW, R.string.changelog_v210_new_2),
                ChangelogChange(ChangeCategory.IMPROVED, R.string.changelog_v210_imp_1)
            )
        ),
        ChangelogEntry(
            version = "2.0.0",
            titleRes = R.string.changelog_v200_title,
            date = "2026-12-03",
            isCurrent = false,
            changes = listOf(
                ChangelogChange(ChangeCategory.NEW, R.string.changelog_v200_new_1),
                ChangelogChange(ChangeCategory.NEW, R.string.changelog_v200_new_2),
                ChangelogChange(ChangeCategory.NEW, R.string.changelog_v200_new_3),
                ChangelogChange(ChangeCategory.IMPROVED, R.string.changelog_v200_imp_1),
                ChangelogChange(ChangeCategory.IMPROVED, R.string.changelog_v200_imp_2),
                ChangelogChange(ChangeCategory.FIXED, R.string.changelog_v200_fix_1),
                ChangelogChange(ChangeCategory.FIXED, R.string.changelog_v200_fix_2),
                ChangelogChange(ChangeCategory.FIXED, R.string.changelog_v200_fix_3)
            )
        ),
        ChangelogEntry(
            version = "1.41.0",
            titleRes = R.string.changelog_v141_title,
            date = "2026-11-18",
            changes = listOf(
                ChangelogChange(ChangeCategory.NEW, R.string.changelog_v141_new_1),
                ChangelogChange(ChangeCategory.IMPROVED, R.string.changelog_v141_imp_1),
                ChangelogChange(ChangeCategory.FIXED, R.string.changelog_v141_fix_1)
            )
        ),
        ChangelogEntry(
            version = "1.40.0",
            titleRes = R.string.changelog_v140_title,
            date = "2026-10-25",
            changes = listOf(
                ChangelogChange(ChangeCategory.NEW, R.string.changelog_v140_new_1),
                ChangelogChange(ChangeCategory.IMPROVED, R.string.changelog_v140_imp_1),
                ChangelogChange(ChangeCategory.FIXED, R.string.changelog_v140_fix_1)
            )
        ),
        ChangelogEntry(
            version = "1.39.0",
            titleRes = R.string.changelog_v139_title,
            date = "2026-09-30",
            changes = listOf(
                ChangelogChange(ChangeCategory.IMPROVED, R.string.changelog_v139_imp_1),
                ChangelogChange(ChangeCategory.FIXED, R.string.changelog_v139_fix_1)
            )
        )
    )
}
