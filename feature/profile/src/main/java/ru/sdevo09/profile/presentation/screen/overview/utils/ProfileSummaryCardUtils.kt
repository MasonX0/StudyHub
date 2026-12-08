// Назначение: Преобразование данных для интерфейса ProfileSummaryCardUtils для профиля.
package ru.sdevo09.profile.presentation.screen.overview.utils

import android.content.res.Resources
import androidx.compose.foundation.layout.*
import ru.sdevo09.profile.R
import ru.sdevo09.profile.presentation.screen.overview.model.ProfileSummaryCardDisplay
import ru.sdevo09.profile.presentation.screen.overview.model.ProfileSummaryCardState

internal fun ProfileSummaryCardState.toDisplay(resources: Resources) =
    ProfileSummaryCardDisplay(
        resources.getString(R.string.profile_summary_subtitle, group, course),
        weeklyTasks.toString(),
        resources.getString(R.string.profile_total, totalTasks),
    )
