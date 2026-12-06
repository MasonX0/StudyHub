package ru.sdevo09.schedule.presentation.component.lessonteacherrow

import ru.sdevo09.schedule.presentation.component.lessonnoterow.toDisplay
import ru.sdevo09.schedule.presentation.component.scheduletools.toDisplay
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.layout.*

internal fun LessonTeacherRowState.toDisplay(localized: Resources) = LessonTeacherRowDisplay(
    context = if (subgroup > 0) localized.getString(StudyLocale.string.studyhub_common_subgroup_room, subgroup, room) else room,
    name = teacher,
)
