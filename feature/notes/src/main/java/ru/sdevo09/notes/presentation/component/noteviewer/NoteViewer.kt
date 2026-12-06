package ru.sdevo09.notes.presentation.component.noteviewer
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.presentation.component.blocksheading.BlocksHeading
import ru.sdevo09.notes.presentation.component.noteblockrow.NoteBlockRow

@Composable
internal fun NoteViewer(state: NoteViewerState, onIntent: (NoteViewerIntent) -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val display = state.toDisplay(LocalContext.current.resources)
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.medium)
    LazyColumn(modifier, verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s300),
                verticalAlignment = Alignment.CenterVertically) {
                ActionIcon(ActionIconState(R.drawable.ic_studyhub_back, stringResource(StudyStrings.string.studyhub_common_back)),
                    onIntent = { onIntent(NoteViewerIntent.Back) })
                Text(buildAnnotatedString {
                    append(display.title)
                    display.roleLabel?.let { role ->
                        append(" ")
                        val roleColor = if (state.role == NoteViewerRole.Teacher) colors.other.noteHigh else colors.other.successForeground
                        withStyle(SpanStyle(color = roleColor)) { append(role) }
                    }
                }, style = typography.title.emphasized, color = colors.text.primary)
            }
        }
        items(display.values) { (label, value) ->
            Column(Modifier.fillMaxWidth().background(colors.background.secondary, shape)
                .border(themeStroke.small, colors.other.surfacePressed, shape).padding(horizontal = spacing.s400, vertical = spacing.s200),
                verticalArrangement = Arrangement.spacedBy(spacing.s100)) {
                Text(label, style = typography.label.regular, color = colors.text.secondary)
                Text(value, style = typography.body.regular, color = colors.text.primary)
            }
        }
        if (display.rows.isNotEmpty()) item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
                EditorActionSurface()
                BlocksHeading(stringResource(StudyLocale.string.studyhub_common_note_blocks))
            }
        }
        items(display.rows, key = { it.id }) { block ->
            NoteBlockRow(listOfNotNull(block.emoji, block.title.ifBlank { block.text }).joinToString(" "), onIntent = { onIntent(NoteViewerIntent.OpenBlock(block)) })
        }
        if (display.edit) item {
            PrimaryButton(PrimaryButtonState(stringResource(StudyLocale.string.studyhub_common_lesson_link)), onIntent = { onIntent(NoteViewerIntent.AttachLesson) },
                modifier = Modifier.fillMaxWidth())
        }
        if (display.edit) item {
            PrimaryButton(PrimaryButtonState(stringResource(StudyLocale.string.studyhub_common_edit)), onIntent = { onIntent(NoteViewerIntent.Edit) },
                modifier = Modifier.fillMaxWidth())
        }
    }
}

@Preview(name = "Преподаватель", widthDp = 350, heightDp = 440, showBackground = true)
@Composable
private fun TeacherNotePreview() {
    AshinaTheme {
        NoteViewer(NoteViewerState(stringResource(StudyLocale.string.studyhub_ui_preview_physics_exam), listOf(Block("1", stringResource(StudyLocale.string.studyhub_ui_preview_formulas))), null,
            NoteViewerRole.Teacher, stringResource(StudyLocale.string.studyhub_ui_preview_exam_questions)), onIntent = {})
    }
}
