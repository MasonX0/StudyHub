package ru.sdevo09.schedule.presentation.component
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.design_system.component.atom.datecell.DateCellAppearance
import ru.sdevo09.design_system.component.atom.datecell.DateCellState
import ru.sdevo09.design_system.component.molecule.calendar.DateStripEntry
import ru.sdevo09.design_system.component.molecule.calendar.DateStripState
import ru.sdevo09.design_system.core.scheme.alias.component.other.ShapeAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.schedule.presentation.model.ScheduleToolsMode
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

internal data class ScheduleToolsDisplay(
    val top: List<ScheduleToolButton>, val bottom: List<ScheduleToolButton>, val strip: DateStripState?,
)

internal fun ScheduleToolsState.toDisplay(localized: Resources, colors: ColorSchemeAlias, shapes: ShapeAlias): ScheduleToolsDisplay {
    val other = colors.other

    val toggle = ScheduleToolButton(
        DesignR.drawable.ic_studyhub_lesson_tool_toggle,
        localized.getString(StudyLocale.string.studyhub_common_schedule_tools),
        45.dp, 24.dp,
        RoundedCornerShape(shapes.medium),
        colors.background.primary,
        other.dateOutline,
        colors.icon.primary,
        4.dp,
        ScheduleIntent.ToggleTools
    )

    val dates = ScheduleToolButton(
        DesignR.drawable.ic_studyhub_schedule_dates,
        localized.getString(StudyLocale.string.studyhub_common_date_strip),
        44.dp, 24.dp,
        CircleShape,
        other.accentTint,
        other.accentPressed,
        colors.icon.primary,
        0.dp,
        ScheduleIntent.ShowDates
    )

    // ИСПОЛЬЗУЕМ ЦВЕТА НЕАКТИВНОЙ ЗАМЕТКИ ДЛЯ ФОНА КАЛЕНДАРЯ
    val calendar = ScheduleToolButton(
        DesignR.drawable.ic_studyhub_schedule_calendar,
        localized.getString(StudyLocale.string.studyhub_common_calendar),
        44.dp, 24.dp,
        CircleShape,
        fill = other.noteLowBackground,          // <-- Бекграунд color/note/low
        border = other.noteLow.copy(alpha = 0.3f), // <-- Легкий бордер в тон
        tint = colors.icon.tertiary,              // <-- Приглушенная иконка (или colors.text.tertiary)
        0.dp,
        null // отключен
    )

    val search = ScheduleToolButton(
        DesignR.drawable.ic_studyhub_schedule_search,
        localized.getString(StudyLocale.string.studyhub_common_search),
        50.dp, 30.dp,
        CircleShape,
        other.accentTint,
        other.accentPressed,
        colors.icon.primary,
        4.dp,
        ScheduleIntent.ShowSearch
    )

    val strip = if (mode == ScheduleToolsMode.Dates) {
        val anchor = selectedDate ?: today
        val first = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val locale = localized.configuration.locales[0] ?: Locale.getDefault()
        DateStripState((0L..13L).map { index ->
            val day = first.plusDays(index)
            DateStripEntry(day.toString(), DateCellState(
                day.dayOfWeek.getDisplayName(TextStyle.SHORT_STANDALONE, locale)
                    .replaceFirstChar { it.titlecase(locale) },
                day.dayOfMonth.toString(),
                if (day == anchor) DateCellAppearance.Filled else DateCellAppearance.Outlined,
            ))
        })
    } else null

    return when (mode) {
        ScheduleToolsMode.Expanded, ScheduleToolsMode.Search -> ScheduleToolsDisplay(listOf(search, calendar), listOf(dates, toggle), null)
        ScheduleToolsMode.Dates -> ScheduleToolsDisplay(emptyList(), listOf(toggle), strip)
        ScheduleToolsMode.Closed -> ScheduleToolsDisplay(emptyList(), listOf(toggle), null)
    }
}