package ru.sdevo09.design_system.component.atom.datecell



data class DateCellState(val weekday: String, val day: String, val appearance: DateCellAppearance)

enum class DateCellAppearance { Filled, Outlined, Plain }

enum class DateCellIntent { Click }
