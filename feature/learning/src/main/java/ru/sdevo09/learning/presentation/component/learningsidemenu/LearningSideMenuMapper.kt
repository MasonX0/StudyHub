package ru.sdevo09.learning.presentation.component

import ru.sdevo09.learning.R

import ru.sdevo09.design_system.R as DesignR

internal fun LearningSideMenuState.toDisplay(): Pair<String, List<LearningSideMenuAction>> {
    val parts = profileName.trim().split(Regex("\\s+"))
    val name = parts.take(2).let { names ->
        names.getOrNull(1)?.firstOrNull()?.let { "${names.first()} $it." } ?: names.firstOrNull().orEmpty()
    }
    return name to listOf(
        LearningSideMenuAction(R.string.learning_settings, DesignR.drawable.ic_studyhub_learning_drawer_settings, LearningSideMenuIntent.Settings),
        LearningSideMenuAction(R.string.learning_feedback, DesignR.drawable.ic_studyhub_learning_drawer_feedback, LearningSideMenuIntent.Feedback),
        LearningSideMenuAction(R.string.learning_about, DesignR.drawable.ic_studyhub_learning_drawer_info, LearningSideMenuIntent.Information),
    )
}
