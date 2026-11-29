package ru.sdevo09.learning.presentation.component

import android.content.res.Resources

import ru.sdevo09.learning.R

import androidx.compose.foundation.layout.*

internal data class LearningHeroDisplay(val subtitle: String, val weekly: String, val total: String)

internal fun LearningHeroState.toDisplay(resources: Resources) =
    LearningHeroDisplay(
        resources.getString(R.string.learning_profile_subtitle, group, course),
        weeklyTasks.toString(),
        resources.getString(R.string.learning_total, totalTasks),
    )
