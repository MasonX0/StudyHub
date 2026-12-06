package ru.sdevo09.schedule.presentation.component.scheduletools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.molecule.calendar.DateStrip
import ru.sdevo09.design_system.component.molecule.calendar.DateStripIntent
import ru.sdevo09.schedule.presentation.component.scheduletools.ScheduleToolButton
import ru.sdevo09.schedule.presentation.component.scheduletools.ScheduleToolsState
import ru.sdevo09.schedule.presentation.component.lessonnoterow.toDisplay
import ru.sdevo09.schedule.presentation.component.lessonteacherrow.toDisplay
import ru.sdevo09.schedule.presentation.component.scheduletools.toDisplay
import ru.sdevo09.schedule.presentation.model.ScheduleToolsMode
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

@Composable
internal fun ScheduleTools(
    state: ScheduleToolsState,
    onIntent: (ScheduleIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val display = state.toDisplay(LocalContext.current.resources, colors, shapes)
    val spacing = AshinaTheme.spacing

    Column(
        modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(spacing.s150),
    ) {
        if (display.top.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.s150),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                display.top.forEach { ScheduleTool(it, onIntent) }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.s300),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            display.strip?.let { strip ->
                DateStrip(
                    strip,
                    onIntent = { event ->
                        when (event) {
                            is DateStripIntent.Select -> onIntent(ScheduleIntent.Calendar.SelectDate(LocalDate.parse(event.key)))
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            display.bottom.forEach {
                ScheduleTool(
                    button = it,
                    onIntent = onIntent,
                    expanded = state.mode != ScheduleToolsMode.Closed,
                )
            }
        }
    }
}

@Composable
private fun ScheduleTool(
    button: ScheduleToolButton,
    onIntent: (ScheduleIntent) -> Unit,
    expanded: Boolean = false,
) {
    val themeStroke = AshinaTheme.stroke
    val stroke = themeStroke.small
    val isEnabled = button.action != null

    val isToggle = button.action == ScheduleIntent.Tools.ToggleTools
    val rotation = if (isToggle) {
        if (expanded) 0f else 180f
    } else 0f

    Box(
        modifier = Modifier
            .size(button.size)
            // Убираем жесткий alpha, так как теперь задаем блеклые цвета в toDisplay
            // .alpha(if (isEnabled) 1f else 0.6f)
            .shadow(button.elevation, button.shape)
            .clip(button.shape)
            .background(button.fill)
            .border(stroke, button.border, button.shape)
            .clickable(enabled = isEnabled, role = Role.Button) {
                button.action?.let(onIntent)
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(button.icon),
            contentDescription = button.label,
            modifier = Modifier
                .size(button.glyph)
                .rotate(rotation),
            tint = button.tint,
        )
    }
}
@Preview(showBackground = true)
@Composable
private fun ScheduleToolsPreview() {
    AshinaTheme(isDarkTheme = false) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            // 1. Закрытое состояние (стрелка вниз-вправо)
            ScheduleTools(
                state = ScheduleToolsState(
                    mode = ScheduleToolsMode.Closed,
                    selectedDate = null,
                    today = LocalDate.now()
                ),
                onIntent = {}
            )

            // 2. Раскрытое состояние (стрелка вверх-вправо, календарь задизейблен)
            ScheduleTools(
                state = ScheduleToolsState(
                    mode = ScheduleToolsMode.Expanded,
                    selectedDate = null,
                    today = LocalDate.now()
                ),
                onIntent = {}
            )

            // 3. Режим выбора дат (DateStrip)
            ScheduleTools(
                state = ScheduleToolsState(
                    mode = ScheduleToolsMode.Dates,
                    selectedDate = LocalDate.now(),
                    today = LocalDate.now()
                ),
                onIntent = {}
            )
        }
    }
}