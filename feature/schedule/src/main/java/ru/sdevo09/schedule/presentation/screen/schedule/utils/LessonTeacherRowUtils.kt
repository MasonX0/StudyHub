// Назначение: Преобразование данных для интерфейса LessonTeacherRowUtils для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.utils

import android.content.res.Resources
import androidx.compose.foundation.layout.*
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonTeacherRowDisplay
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonTeacherRowState

internal fun LessonTeacherRowState.toDisplay(localized: Resources) = LessonTeacherRowDisplay(
    context = if (subgroup > 0) localized.getString(StudyLocale.string.studyhub_common_subgroup_room, subgroup, room) else room,
    name = teacher,
)
