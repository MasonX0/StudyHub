// Назначение: Компонент интерфейса LessonDetailsSheet для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.components.lessondetailssheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState
import ru.sdevo09.schedule.domain.model.NoteType
import ru.sdevo09.schedule.presentation.screen.schedule.components.lessonnoterow.LessonNoteRow
import ru.sdevo09.schedule.presentation.screen.schedule.components.lessonteacherrow.LessonTeacherRow
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonNoteRowState
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonSheetState
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonTeacherRowState
import ru.sdevo09.schedule.presentation.shared.model.LessonType
import ru.sdevo09.schedule.presentation.shared.model.ScheduleIntent
import ru.sdevo09.schedule.presentation.shared.utils.toLessonAppearance

@Composable
internal fun LessonDetailsSheet(
    state: LessonSheetState,
    onIntent: (ScheduleIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AshinaSheet(AshinaSheetState(visible = true), onIntent = { onIntent(ScheduleIntent.Lesson.CloseLesson) }, modifier = modifier) {
        LessonDetailsContent(state, onIntent)
    }
}

@Composable
private fun LessonDetailsContent(state: LessonSheetState, onIntent: (ScheduleIntent) -> Unit) {
    val typography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val shapes = AshinaTheme.shape
    val appearance = state.appearance.toLessonAppearance(colors)
    val close = { onIntent(ScheduleIntent.Lesson.CloseLesson) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        SheetCloseHeader(stringResource(StudyLocale.string.studyhub_common_lesson_about), onIntent = close)
        Text(state.title, style = typography.headline.emphasized, color = colors.text.primary)
        val context = androidx.compose.ui.platform.LocalContext.current
        Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.s100)) {
                Text(state.type, style = typography.title.emphasized, color = appearance.accent)
                Text(listOfNotNull(state.date, state.time, state.room).joinToString(" · "),
                    style = typography.label.regular, color = colors.text.primary)
            }
            state.addNote?.let { intent -> LessonAction(StudyLocale.drawable.ic_studyhub_add_small,
                stringResource(StudyLocale.string.studyhub_common_add_note)) { onIntent(intent) } }
            LessonAction(StudyLocale.drawable.ic_studyhub_share, stringResource(StudyLocale.string.studyhub_common_share)) {
                val share = android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(android.content.Intent.EXTRA_TEXT, listOf(state.title, state.time, state.lessonId).joinToString(" · "))
                context.startActivity(android.content.Intent.createChooser(share, null))
            }
        }
        state.status?.let { Text(it) }
        state.rows.forEach { row -> LessonTeacherRow(row, onIntent = { onIntent(ScheduleIntent.Lesson.OpenTeacher(it)) }) }
        state.retry?.let { intent -> PrimaryButton(PrimaryButtonState(stringResource(StudyLocale.string.studyhub_common_retry_load)), onIntent = { onIntent(intent) }, modifier = Modifier.fillMaxWidth()) }
        if (state.addNote != null || state.notes.isNotEmpty()) {
            EditorActionSurface()
            Text(stringResource(StudyStrings.string.studyhub_common_notes), style = typography.title.regular, color = colors.text.primary)
        }
        state.notes.forEach { note ->
            LessonNoteRow(note, onIntent = { onIntent(ScheduleIntent.Lesson.OpenLessonNote(it)) })
        }
        if (state.notesFailed) Text(stringResource(StudyLocale.string.studyhub_common_notes_error))
        state.addNote?.let { intent ->
            Row(Modifier.fillMaxWidth().background(colors.background.tertiary, RoundedCornerShape(shapes.medium))
                .padding(spacing.s200), horizontalArrangement = Arrangement.End) {
                LessonAction(StudyLocale.drawable.ic_studyhub_add_small, stringResource(StudyLocale.string.studyhub_common_add_note)) { onIntent(intent) }
            }
        }
    }
}

@Composable
private fun LessonAction(icon: Int, label: String, onClick: () -> Unit) {
    ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon(
        ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState(icon, label, squared = true),
        onIntent = { onClick() })
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun LessonDetailsSheetPreview() {
    AshinaTheme {
        LessonDetailsContent(
            LessonSheetState(
                title = stringResource(StudyLocale.string.studyhub_ui_preview_physics),
                time = "08:45–10:20",
                date = stringResource(StudyLocale.string.studyhub_ui_preview_date),
                type = stringResource(StudyLocale.string.studyhub_ui_preview_math_practice),
                appearance = LessonType.Practice,
                room = "1-333",
                rows = listOf(LessonTeacherRowState(stringResource(StudyLocale.string.studyhub_ui_preview_teacher), "1-333", 0)),
                notes = listOf(LessonNoteRowState("note", stringResource(StudyLocale.string.studyhub_ui_preview_exam),
                    stringResource(StudyLocale.string.studyhub_ui_preview_review), NoteType.LECTOR)),
                notesFailed = false, status = null, retry = null, addNote = ScheduleIntent.Lesson.AddNote("lesson"),
            ),
            onIntent = {},
        )
    }
}
