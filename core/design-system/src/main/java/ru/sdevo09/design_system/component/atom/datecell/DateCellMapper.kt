package ru.sdevo09.design_system.component.atom.datecell

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class DateCellDisplayState(
    val weekday: String,
    val day: String,
    val selected: Boolean,
    val background: Color,
    val weekdayColor: Color,
    val dayColor: Color,
    val outline: Color?,
)

internal fun DateCellState.toDateCellDisplayState(themeColors: ColorSchemeAlias): DateCellDisplayState {
    val colors = themeColors
    val filled = this.appearance == DateCellAppearance.Filled
    return DateCellDisplayState(
        weekday = this.weekday,
        day = this.day,
        selected = filled,
        background = if (filled) colors.other.accentPrimary else colors.background.secondary,
        weekdayColor = if (filled) colors.other.accentOnAccent else colors.text.secondary,
        dayColor = if (filled) colors.other.accentOnAccent else colors.text.primary,
        outline = colors.other.dateOutline.takeIf { this.appearance == DateCellAppearance.Outlined },
    )
}
