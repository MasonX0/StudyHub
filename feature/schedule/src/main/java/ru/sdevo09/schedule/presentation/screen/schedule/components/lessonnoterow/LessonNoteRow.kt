// Назначение: Компонент интерфейса LessonNoteRow для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.components.lessonnoterow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.schedule.domain.model.NoteType
import ru.sdevo09.schedule.presentation.screen.schedule.components.lessonnotedivider.LessonNoteDivider
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonNoteRowState
import ru.sdevo09.schedule.presentation.screen.schedule.utils.toDisplay

@Composable
internal fun LessonNoteRow(
    state: LessonNoteRowState,
    onIntent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography

    val display = state.toDisplay(LocalContext.current.resources, colors)
    val shape = RoundedCornerShape(shapes.medium)

    // Проверка на пустую свою заметку (только для NoteType.USER)
    val isEmptyUserNote = state.type == NoteType.USER &&
            state.title.isBlank() &&
            state.preview.isBlank()

    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(display.background)
            .border(themeStroke.small, display.accent.copy(alpha = .5f), shape)
            .clickable(role = Role.Button) { onIntent(state.id) }
            .padding(horizontal = spacing.s300),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.s200)
    ) {
        // Вынесенный девайдер слева
        LessonNoteDivider(
            color = display.accent,
            modifier = Modifier.height (48.dp), // Задаем минимальную высоту, чтобы девайдер не схлопнулся
            isOutlineOnly = isEmptyUserNote
        )

        Column(Modifier.weight(1f)) {
            if (state.title.isNotBlank()) {
                Text(
                    state.title,
                    style = typography.body.emphasized,
                    color = colors.text.primary
                )
            }
            if (state.preview.isNotBlank()) {
                Text(
                    state.preview,
                    style = typography.label.regular,
                    color = colors.text.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Text(
            display.label,
            style = typography.label.emphasized,
            color = display.accent
        )
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun LessonNoteRowPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        Column(
            Modifier
                .fillMaxWidth()
                .padding(spacing.s300),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            LessonNoteRow(
                state = LessonNoteRowState(
                    id = "1",
                    title = "Будет контрольная",
                    preview = "Повторите параграф 4.3",
                    type = NoteType.LECTOR,
                ),
                onIntent = {},
            )

            LessonNoteRow(
                state = LessonNoteRowState(
                    id = "2",
                    title = "Материалы",
                    preview = "Ребят, изучите презентацию",
                    type = NoteType.GROUP_LEADER,
                ),
                onIntent = {},
            )

            LessonNoteRow(
                state = LessonNoteRowState(
                    id = "3",
                    title = "Подготовиться",
                    preview = "Прочитать главу 5",
                    type = NoteType.USER,
                ),
                onIntent = {},
            )

            LessonNoteRow(
                state = LessonNoteRowState(
                    id = "4",
                    title = "",
                    preview = "",
                    type = NoteType.USER,
                ),
                onIntent = {},
            )
        }
    }
}
