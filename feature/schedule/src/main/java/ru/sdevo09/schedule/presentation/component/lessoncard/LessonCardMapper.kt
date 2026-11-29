package ru.sdevo09.schedule.presentation.component

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import ru.sdevo09.design_system.core.scheme.alias.component.other.SpacingAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class LessonCardDisplayState(
    val id: String,
    val number: String?,
    val time: String,
    val title: String,
    val teacher: String?,
    val headerRooms: List<String>,
    val subgroups: List<LessonCardSubgroup>,
    val label: String,
    val accent: Color,
    val roomBackground: Color,
    val outline: Color,
    val shadowElevation: Dp,
    val cardBackground: Color,
)

internal fun LessonCardState.toLessonCardDisplayState(themeColors: ColorSchemeAlias, themeSpacing: SpacingAlias): LessonCardDisplayState {
    val colors = themeColors.other
    val spacing = themeSpacing
    val (accent, background) = type.toLessonAppearance(themeColors)
    val splitLab = type == LessonType.Lab && subgroups.size > 1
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
        roomBackground = background,
        outline = if (isActive) accent else colors.borderDefault,
        cardBackground = if (isActive) background else themeColors.background.secondary,
        shadowElevation = if (isActive) spacing.s200 else spacing.s0,
    )
}
