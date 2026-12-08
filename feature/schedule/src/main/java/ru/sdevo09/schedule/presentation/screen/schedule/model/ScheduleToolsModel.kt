// Назначение: Модель состояния ScheduleToolsModel для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.model

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import java.time.LocalDate
import ru.sdevo09.design_system.component.molecule.calendar.DateStripState
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent
import ru.sdevo09.schedule.presentation.shared.model.ScheduleToolsMode

internal data class ScheduleToolsState(val mode: ScheduleToolsMode, val selectedDate: LocalDate?, val today: LocalDate)

internal data class ScheduleToolButton(
    val icon: Int, val label: String, val size: Dp, val glyph: Dp, val shape: Shape,
    val fill: Color, val border: Color, val tint: Color, val elevation: Dp, val action: ScheduleIntent?,
)

internal data class ScheduleToolsDisplay(
    val top: List<ScheduleToolButton>, val bottom: List<ScheduleToolButton>, val strip: DateStripState?,
)
