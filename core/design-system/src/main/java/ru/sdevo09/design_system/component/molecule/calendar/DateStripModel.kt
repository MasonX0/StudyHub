package ru.sdevo09.design_system.component.molecule.calendar

import ru.sdevo09.design_system.component.atom.datecell.DateCellState

data class DateStripEntry(val key: String, val cell: DateCellState)

data class DateStripState(val entries: List<DateStripEntry>)

sealed interface DateStripIntent {
    data class Select(val key: String) : DateStripIntent
}
