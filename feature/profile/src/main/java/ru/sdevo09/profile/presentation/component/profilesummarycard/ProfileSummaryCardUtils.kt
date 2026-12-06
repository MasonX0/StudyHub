package ru.sdevo09.profile.presentation.component.profilesummarycard

import android.content.res.Resources

import ru.sdevo09.profile.R

import androidx.compose.foundation.layout.*

internal fun ProfileSummaryCardState.toDisplay(resources: Resources) =
    ProfileSummaryCardDisplay(
        resources.getString(R.string.profile_summary_subtitle, group, course),
        weeklyTasks.toString(),
        resources.getString(R.string.profile_total, totalTasks),
    )
