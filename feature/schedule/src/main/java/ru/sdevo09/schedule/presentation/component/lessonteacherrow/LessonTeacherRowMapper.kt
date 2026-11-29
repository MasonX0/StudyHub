package ru.sdevo09.schedule.presentation.component
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.layout.*

internal data class LessonTeacherRowDisplay(val context: String, val name: String)

internal fun LessonTeacherRowState.toDisplay(localized: Resources) = LessonTeacherRowDisplay(
    context = if (subgroup > 0) localized.getString(StudyLocale.string.studyhub_common_subgroup_room, subgroup, room) else room,
    name = teacher,
)
