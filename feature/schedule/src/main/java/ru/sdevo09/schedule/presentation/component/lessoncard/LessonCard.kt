package ru.sdevo09.schedule.presentation.component
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import ru.sdevo09.design_system.AshinaTheme
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import ru.sdevo09.schedule.R as ScheduleResources
import ru.sdevo09.schedule.domain.model.CheckedIn
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.state.InteractionState

@Composable
internal fun LessonCard(
    state: LessonCardState,
    onIntent: (LessonCardIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val display = state.toLessonCardDisplayState(colors, spacing)
    val shape = RoundedCornerShape(shapes.medium)
    val shadow = Modifier.shadow(display.shadowElevation, shape, clip = false,
        ambientColor = display.accent, spotColor = display.accent)
    Column(
        modifier.fillMaxWidth().then(shadow).clip(shape).background(display.cardBackground)
            .border(themeStroke.small, display.outline, shape)
            .clickable(role = Role.Button) { onIntent(LessonCardIntent.Open(display.id)) }
            .padding(horizontal = spacing.s400, vertical = spacing.s150),
        verticalArrangement = Arrangement.spacedBy(spacing.s100),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
            display.number?.let { Text(it, color = colors.text.tertiary, style = typography.title.emphasized) }
            Row(
                Modifier.background(colors.other.noteLowBackground, RoundedCornerShape(shapes.small))
                    .padding(horizontal = spacing.s200, vertical = spacing.s100),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s100),
            ) {
                Text(display.time, style = typography.title.emphasized, color = colors.text.primary)
                display.headerRooms.forEach { LessonRoomBadge(it, display.accent, display.roomBackground) }
            }
            androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
            if (state.hasNote) {
                Image(painterResource(StudyLocale.drawable.ic_studyhub_note_block_add),
                    contentDescription = stringResource(StudyLocale.string.studyhub_common_notes),
                    modifier = Modifier.size(spacing.s500), colorFilter = ColorFilter.tint(display.accent))
            }
            state.checkedIn?.let { checkIn ->
                val checked = checkIn == CheckedIn.CHECKED_IN
                ActionIcon(ActionIconState(
                    StudyLocale.drawable.ic_studyhub_calendar_check,
                    stringResource(if (checked) ScheduleResources.string.schedule_checked_in else ScheduleResources.string.schedule_check_in),
                    ActionIconStyle.Subtle,
                    if (checked) InteractionState.Disabled else InteractionState.Default,
                ), onIntent = { onIntent(LessonCardIntent.CheckIn(display.id)) })
            }
        }
        Text(display.title, style = typography.title.emphasized, color = colors.text.primary)
        if (display.subgroups.isNotEmpty()) {
            display.subgroups.forEach { subgroup ->
                Text(stringResource(StudyLocale.string.studyhub_common_subgroup, subgroup.number), color = display.accent, style = typography.body.emphasized)
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                    Text(subgroup.teacher, modifier = Modifier.weight(1f),
                        style = typography.body.regular, color = colors.text.secondary)
                    LessonRoomBadge(subgroup.room, display.accent, display.roomBackground)
                }
            }
        } else {
            display.teacher?.let { Text(it, style = typography.body.regular, color = colors.text.secondary) }
        }
        Text(display.label, modifier = if (display.subgroups.isNotEmpty()) Modifier.align(Alignment.CenterHorizontally) else Modifier,
            style = typography.label.emphasized, color = display.accent)
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun LessonCardStatesPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        val title = stringResource(StudyLocale.string.studyhub_ui_preview_physics)
        val teacher = stringResource(StudyLocale.string.studyhub_ui_preview_teacher)
        Column(Modifier.padding(spacing.s300), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
            LessonType.entries.forEach { type ->
                val subgroups = if (type == LessonType.Lab) listOf(
                    LessonCardSubgroup(1, teacher, "1-333"),
                    LessonCardSubgroup(2, teacher, "1-334"),
                ) else emptyList()
                val example = LessonCardState(
                    id = type.name, type = type, isActive = false, lessonNumber = "1",
                    time = "08:45–10:20", title = title, teacher = teacher, rooms = listOf("1-333"),
                    subgroups = subgroups, label = type.name, hasNote = true,
                )
                LessonCard(example, onIntent = {})
                LessonCard(example.copy(isActive = true, checkedIn = CheckedIn.NEED_TO_CHECK), onIntent = {})
            }
        }
    }
}
