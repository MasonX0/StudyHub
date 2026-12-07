// Назначение: Преобразование данных для интерфейса LessonCardUtils для расписания.
package ru.sdevo09.schedule.presentation.shared.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import ru.sdevo09.design_system.core.scheme.alias.component.other.SpacingAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.schedule.presentation.shared.model.LessonAppearance
import ru.sdevo09.schedule.presentation.shared.model.LessonCardDisplayState
import ru.sdevo09.schedule.presentation.shared.model.LessonCardState
import ru.sdevo09.schedule.presentation.shared.model.LessonType

internal fun LessonType.toLessonAppearance(theme: ColorSchemeAlias): LessonAppearance {
    val colors = theme.other
    return when (this) {
        LessonType.Lecture -> LessonAppearance(colors.successForeground, colors.successBackground)
        LessonType.Practice -> LessonAppearance(colors.accentPrimary, colors.accentSubtle)
        LessonType.Lab -> LessonAppearance(colors.noteMedium, colors.noteMediumBackground)
        LessonType.Conference -> LessonAppearance(colors.legacyPurple, colors.noteLowBackground)
    }
}

internal fun LessonCardState.toLessonCardDisplayState(
    themeColors: ColorSchemeAlias,
    themeSpacing: SpacingAlias,
): LessonCardDisplayState {
    val colors = themeColors.other
    val spacing = themeSpacing
    val (accent, background) = type.toLessonAppearance(themeColors)
    val splitLab = type == LessonType.Lab && subgroups.size > 1

    // "Полупрозрачность" запекаем заранее поверх базового фона экрана,
    // чтобы итоговый cardBackground был НЕПРОЗРАЧНЫМ.
    // Иначе dropShadow просвечивает сквозь карточку и даёт сплошную заливку.
    val rawCardBackground = if (isActive) background else themeColors.background.secondary
    val opaqueCardBackground = rawCardBackground
        .copy(alpha = 0.55f)
        .compositeOver(themeColors.background.primary)

    return LessonCardDisplayState(
        id = id,
        number = lessonNumber?.takeIf { it.isNotBlank() }?.let { "$it." },
        time = time,
        title = title,
        teacher = teacher.takeUnless { splitLab },
        headerRooms = if (splitLab) emptyList() else rooms,
        subgroups = if (splitLab) subgroups else emptyList(),
        label = label,
        accent = accent,
        timeBackground = if (isActive) colors.noteLowBackground else Color.Transparent,
        timeSectionBorderColor = if (isActive) themeColors.icon.tertiary else themeColors.background.primary,
        roomBackground = if (isActive) background else Color.Transparent,
        outline = if (isActive) accent else colors.borderDefault,
        cardBackground = opaqueCardBackground,   // ← непрозрачный
        shadowElevation = if (isActive) spacing.s200 else spacing.s0,
    )
}
