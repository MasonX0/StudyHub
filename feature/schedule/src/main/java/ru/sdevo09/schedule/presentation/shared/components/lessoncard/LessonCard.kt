// Назначение: Компонент интерфейса LessonCard для расписания.
package ru.sdevo09.schedule.presentation.shared.components.lessoncard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.schedule.R as ScheduleResources
import ru.sdevo09.schedule.domain.model.CheckedIn
import ru.sdevo09.schedule.presentation.screen.schedule.components.fields.lessonroombadge.LessonRoomBadge
import ru.sdevo09.schedule.presentation.shared.model.LessonCardIntent
import ru.sdevo09.schedule.presentation.shared.model.LessonCardState
import ru.sdevo09.schedule.presentation.shared.model.LessonCardSubgroup
import ru.sdevo09.schedule.presentation.shared.model.LessonType
import ru.sdevo09.schedule.presentation.shared.utils.toLessonCardDisplayState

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

    // Тень «как в батум-баре»: два слоя dropShadow.
    // 1) близкий плотный контакт, 2) мягкая аура.
    // Только для активной карточки (shadowElevation > 0).
    val glowModifier = if (display.shadowElevation > 0.dp) {
        Modifier

            .dropShadow(
                shape,
                Shadow(
                    radius =8.dp,
                    color = when (state.type) {
                        LessonType.Practice -> colors.other.systemBlue
                        LessonType.Lecture -> colors.other.successGlow
                        LessonType.Lab -> colors.other.labGlow
                        LessonType.Conference -> colors.other.legacyPurple
                    },
                ),
            )
    } else {
        Modifier
    }

    Column(
        modifier
            .fillMaxWidth()
            .then(glowModifier)                  // 1. аура снаружи
            .clip(shape)                         // 2. обрезаем по форме
            .background(display.cardBackground)  // 3. непрозрачный фон — перекрывает тень внутри
            .border(themeStroke.small, display.outline, shape)
            .clickable(role = Role.Button) {
                onIntent(LessonCardIntent.Open(display.id))
            }
            .padding(horizontal = spacing.s400, vertical = spacing.s150),
        verticalArrangement = Arrangement.spacedBy(spacing.s100),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            display.number?.let {
                Text(it, color = colors.text.tertiary, style = typography.title.emphasized)
            }
            Row(
                Modifier
                    .background(display.timeBackground, RoundedCornerShape(shapes.small))
                    .border(
                        (0.1).dp,
                        color = display.timeSectionBorderColor,
                        RoundedCornerShape(shapes.small),
                    )
                    .padding(horizontal = spacing.s200, vertical = spacing.s100),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s100),
            ) {
                Text(display.time, style = typography.title.emphasized, color = colors.text.primary)
                display.headerRooms.forEach {
                    LessonRoomBadge(it, display.accent, display.roomBackground)
                }
            }
            Spacer(Modifier.weight(1f))
            if (state.hasNote) {
                Image(
                    painterResource(StudyLocale.drawable.ic_studyhub_schedule_status),
                    contentDescription = stringResource(StudyLocale.string.studyhub_common_notes),
                    modifier = Modifier.size(spacing.s500),
                    colorFilter = ColorFilter.tint(display.accent),
                )
            }
            state.checkedIn?.let { checkIn ->
                val checked = checkIn == CheckedIn.CHECKED_IN
                ActionIcon(
                    ActionIconState(
                        if (checked) StudyLocale.drawable.ic_studyhub_selection_checked
                        else StudyLocale.drawable.ic_studyhub_selection_empty,
                        stringResource(
                            if (checked) ScheduleResources.string.schedule_checked_in
                            else ScheduleResources.string.schedule_check_in
                        ),
                        ActionIconStyle.Subtle,
                        if (checked) InteractionState.Disabled else InteractionState.Default,
                    ),
                    onIntent = { onIntent(LessonCardIntent.CheckIn(display.id)) },
                )
            }
        }
        Text(display.title, style = typography.title.emphasized, color = colors.text.primary)
        if (display.subgroups.isNotEmpty()) {
            display.subgroups.forEach { subgroup ->
                Text(
                    stringResource(StudyLocale.string.studyhub_common_subgroup, subgroup.number),
                    color = display.accent,
                    style = typography.body.emphasized,
                )
                Box(modifier.width(100.dp)) {
                    EditorActionSurface(color = display.accent)

                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s200),
                ) {
                    Text(
                        subgroup.teacher,
                        modifier = Modifier.weight(1f),
                        style = typography.body.regular,
                        color = colors.text.secondary,
                    )
                    LessonRoomBadge(subgroup.room, display.accent, display.roomBackground)
                }
            }
        } else {
            display.teacher?.let {
                Text(it, style = typography.body.regular, color = colors.text.secondary)
            }
        }
        Text(
            display.label,
            modifier = if (display.subgroups.isNotEmpty())
                Modifier.align(Alignment.CenterHorizontally) else Modifier,
            style = typography.label.emphasized,
            color = display.accent,
        )
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun LessonCardStatesPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        val title = stringResource(StudyLocale.string.studyhub_ui_preview_physics)
        val teacher = stringResource(StudyLocale.string.studyhub_ui_preview_teacher)
        Column(
            Modifier.padding(spacing.s300),
            verticalArrangement = Arrangement.spacedBy(spacing.s300),
        ) {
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
                LessonCard(
                    example.copy(isActive = true, checkedIn = CheckedIn.NEED_TO_CHECK),
                    onIntent = {},
                )
            }
        }
    }
}
