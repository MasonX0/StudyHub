package ru.sdevo09.schedule.presentation.component
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import ru.sdevo09.schedule.presentation.model.ScheduleToolsMode
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import java.time.LocalDate
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.molecule.calendar.DateStrip
import ru.sdevo09.design_system.component.molecule.calendar.DateStripIntent
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

@Composable
internal fun ScheduleTools(state: ScheduleToolsState, onIntent: (ScheduleIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val display = state.toDisplay(LocalContext.current.resources, colors, shapes)
    val spacing = AshinaTheme.spacing
    Column(modifier, horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(spacing.s150)) {
        if (display.top.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(spacing.s150),
            verticalAlignment = Alignment.CenterVertically) {
            display.top.forEach { ScheduleTool(it, onIntent) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s300), verticalAlignment = Alignment.CenterVertically) {
            display.strip?.let { strip ->
                DateStrip(strip, onIntent = { event ->
                    when (event) {
                        is DateStripIntent.Select -> onIntent(ScheduleIntent.SelectDate(LocalDate.parse(event.key)))
                    }
                }, modifier = Modifier.weight(1f))
            }
            display.bottom.forEach { ScheduleTool(it, onIntent, expanded = state.mode != ScheduleToolsMode.Closed) }
        }
    }
}

@Composable
private fun ScheduleTool(button: ScheduleToolButton, onIntent: (ScheduleIntent) -> Unit, expanded: Boolean = false) {
    val themeStroke = AshinaTheme.stroke
    val stroke = themeStroke.small
    Box(Modifier.size(button.size).shadow(button.elevation, button.shape)
        .clip(button.shape).background(button.fill).border(stroke, button.border, button.shape)
        .clickable(enabled = button.action != null, role = Role.Button) { button.action?.let(onIntent) },
        contentAlignment = Alignment.Center) {
        Icon(painterResource(button.icon), button.label, Modifier.size(button.glyph).rotate(if (expanded && button.action == ScheduleIntent.ToggleTools) 90f else 0f), tint = button.tint)
    }
}
