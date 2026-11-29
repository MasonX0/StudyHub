package ru.sdevo09.schedule.presentation.component
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.schedule.domain.model.NoteType

internal data class LessonNoteRowDisplay(val label: String, val accent: Color, val background: Color)

internal fun LessonNoteRowState.toDisplay(localized: Resources, colors: ColorSchemeAlias): LessonNoteRowDisplay {
    val palette = colors.other
    return when (type) {
        NoteType.LECTOR -> LessonNoteRowDisplay(localized.getString(StudyLocale.string.studyhub_common_teacher), palette.noteHigh, palette.noteHighBackground)
        NoteType.GROUP_LEADER -> LessonNoteRowDisplay(localized.getString(StudyLocale.string.studyhub_common_group_lead), palette.noteMedium, palette.noteMediumBackground)
        NoteType.USER -> LessonNoteRowDisplay(localized.getString(StudyLocale.string.studyhub_common_my_note), palette.noteLow, palette.noteLowBackground)
    }
}
