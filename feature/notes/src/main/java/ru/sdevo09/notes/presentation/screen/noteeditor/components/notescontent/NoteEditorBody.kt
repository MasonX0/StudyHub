// Назначение: Форма редактирования заметки и её блоков.
package ru.sdevo09.notes.presentation.screen.noteeditor.components.notescontent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.molecule.textinput.TextInput
import ru.sdevo09.design_system.component.molecule.textinput.TextInputState
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.presentation.screen.noteeditor.components.editortextblock.EditorTextBlock
import ru.sdevo09.notes.presentation.screen.noteeditor.components.emptyblocks.EmptyNoteBlocks
import ru.sdevo09.notes.presentation.screen.noteeditor.model.EditorTextBlockState
import ru.sdevo09.notes.presentation.screen.shared.NotebookScaffold
import ru.sdevo09.notes.presentation.screen.shared.components.blocksheading.BlocksHeading
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState
import ru.sdevo09.notes.presentation.screen.shared.utils.toNotesDisplayState

@Composable
internal fun NoteEditorBody(state: NotesState.Content, onIntent: (NotesIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeTypography = AshinaTheme.typography
    val display = requireNotNull(state.toNotesDisplayState(LocalContext.current.resources))
    val spacing = AshinaTheme.spacing
    NotebookScaffold(modifier, header = { NotesEditorHeader(display, state, onIntent) }) { body ->
        Box(body.padding(top = spacing.s300)) {
            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(spacing.s300),
                contentPadding = PaddingValues(bottom = if (display.secondary != null) 72.dp else spacing.s0)) {
                display.lessonTitle?.let { title ->
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                            Text(stringResource(StudyStrings.string.studyhub_common_linked_lesson),
                                style = themeTypography.label.regular, color = colors.text.secondary)
                            Text(title, style = themeTypography.label.emphasized, color = colors.other.successForeground)
                        }
                    }
                }
                display.blockTitle?.let { title ->
                    item {
                        TextInput(TextInputState(stringResource(StudyStrings.string.studyhub_common_name), title, singleLine = true, placeholder = "-"),
                            onIntent = { onIntent(NotesIntent.Blocks.EditBlockTitle(it)) })
                    }
                }
                item {
                    if (display.isTopicEditor) ru.sdevo09.notes.presentation.screen.shared.components.notescontent.TopicNameField(display.inputValue) { onIntent(display.onEdit(it)) }
                    else TextInput(TextInputState(display.inputLabel, display.inputValue, singleLine = display.blockTitle == null, placeholder = "-"),
                        onIntent = { onIntent(display.onEdit(it)) })
                }
                display.description?.let { description ->
                    item { TextInput(TextInputState(stringResource(StudyStrings.string.studyhub_common_description), description, placeholder = "-"),
                        onIntent = { onIntent(NotesIntent.Editor.EditNoteDescription(it)) }) }
                }
                (display.blockEmoji ?: state.note?.emoji.orEmpty().takeIf { display.description != null })?.let { emoji ->
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(
                            spacing.s200, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(StudyStrings.string.studyhub_common_emoji), color = colors.text.primary,
                                style = themeTypography.body.regular)
                            Pill(PillState(emoji.ifBlank { "+" }), onIntent = { onIntent(if (state.block == null) NotesIntent.Editor.ShowEmojiPicker else NotesIntent.Blocks.ShowEmojiPicker) })
                        }
                    }
                }
                display.secondary?.let { action ->
                    item {
                        BlocksHeading(stringResource(StudyStrings.string.studyhub_common_note_blocks))
                    }
                    if (display.rows.isEmpty()) {
                        item {
                            EmptyNoteBlocks(onIntent = { onIntent(action.action) })
                        }
                    }
                }
                items(display.rows, key = { it.key }) { row ->
                    EditorTextBlock(EditorTextBlockState(row.label, row.preview, row.emoji), onIntent = { onIntent(row.action) })
                }
            }
            display.secondary?.let { action ->
                Row(Modifier.align(Alignment.BottomEnd).padding(bottom = spacing.s400),
                    horizontalArrangement = Arrangement.spacedBy(spacing.s300)) {
                    if (state.note?.authorRole == NoteAuthorRole.Personal) {
                        ActionIcon(ActionIconState(StudyStrings.drawable.ic_studyhub_lesson_link,
                            stringResource(StudyStrings.string.studyhub_common_lesson_link), ActionIconStyle.Accent, interaction = if (state.originalNote == null) InteractionState.Disabled else InteractionState.Default, squared = true),
                            onIntent = { onIntent(NotesIntent.Editor.ShowLessonPicker) })
                    }
                    if (display.rows.isNotEmpty()) {
                        ActionIcon(ActionIconState(StudyStrings.drawable.ic_studyhub_notes_add_block,
                            action.label, ActionIconStyle.Accent, squared = true),
                            onIntent = { onIntent(action.action) })
                    }
                }
            }
        }
    }
}
