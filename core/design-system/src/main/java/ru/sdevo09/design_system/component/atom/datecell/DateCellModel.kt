package ru.sdevo09.design_system.component.atom.datecell

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color



data class DateCellState(val weekday: String, val day: String, val appearance: DateCellAppearance)

enum class DateCellAppearance { Filled, Outlined, Plain }

enum class DateCellIntent { Click }

internal data class DateCellDisplayState(
    val weekday: String,
    val day: String,
    val selected: Boolean,
    val background: Color,
    val weekdayColor: Color,
    val dayColor: Color,
    val outline: Color?,
)
