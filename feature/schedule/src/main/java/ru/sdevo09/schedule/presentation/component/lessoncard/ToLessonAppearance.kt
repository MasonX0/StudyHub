package ru.sdevo09.schedule.presentation.component

import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal fun LessonType.toLessonAppearance(theme: ColorSchemeAlias): LessonAppearance {
    val colors = theme.other
    return when (this) {
        LessonType.Lecture -> LessonAppearance(colors.successForeground, colors.successBackground)
        LessonType.Practice -> LessonAppearance(colors.accentPrimary, colors.accentSubtle)
        LessonType.Lab -> LessonAppearance(colors.noteMedium, colors.noteMediumBackground)
        LessonType.Conference -> LessonAppearance(colors.legacyPurple, colors.noteLowBackground)
    }
}
