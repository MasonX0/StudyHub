package ru.sdevo09.learning.presentation.component

import ru.sdevo09.learning.R

import androidx.compose.foundation.layout.*
import ru.sdevo09.design_system.R as DesignR

internal fun LearningMenuSheetState.toDisplay(): Pair<String, List<LearningMenuSheetAction>> {
    val parts = profileName.trim().split(Regex("\\s+"))
    val name = parts.take(2).let { names ->
        names.getOrNull(1)?.firstOrNull()?.let { "${names.first()} $it." } ?: names.firstOrNull().orEmpty()
    }
    return name to listOf(
        LearningMenuSheetAction(R.string.learning_settings, DesignR.drawable.ic_studyhub_learning_drawer_settings, LearningMenuSheetIntent.Settings),
        LearningMenuSheetAction(R.string.learning_feedback, DesignR.drawable.ic_studyhub_learning_drawer_feedback, LearningMenuSheetIntent.Feedback),
        LearningMenuSheetAction(R.string.learning_about, DesignR.drawable.ic_studyhub_learning_drawer_info, LearningMenuSheetIntent.Information),
    )
}
