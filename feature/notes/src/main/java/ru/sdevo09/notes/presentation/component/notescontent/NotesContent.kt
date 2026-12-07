package ru.sdevo09.notes.presentation.component.notescontent

import ru.sdevo09.design_system.component.state.InteractionState

import ru.sdevo09.notes.presentation.component.blocksheading.BlocksHeading
import ru.sdevo09.notes.presentation.component.editortextblock.EditorTextBlock
import ru.sdevo09.notes.presentation.component.editortextblock.EditorTextBlockState
import ru.sdevo09.notes.presentation.component.emptyblocks.EmptyNoteBlocks
import ru.sdevo09.notes.presentation.component.heading.Heading
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import ru.sdevo09.notes.R as NoteR
import ru.sdevo09.design_system.component.atom.divider.EditorActionSurface
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.pill.Pill
import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.molecule.textinput.TextInput
import ru.sdevo09.design_system.component.molecule.textinput.TextInputState
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.presentation.component.editorheader.NoteEditorHeader
import ru.sdevo09.notes.presentation.component.editorheader.NoteEditorHeaderIntent
import ru.sdevo09.notes.presentation.component.editorheader.NoteEditorHeaderState
import ru.sdevo09.notes.presentation.component.notelist.NoteList
import ru.sdevo09.notes.presentation.component.notelist.NoteListState
import ru.sdevo09.notes.presentation.component.noteviewer.NoteViewer
import ru.sdevo09.notes.presentation.component.noteviewer.NoteViewerIntent
import ru.sdevo09.notes.presentation.component.noteviewer.NoteViewerRole
import ru.sdevo09.notes.presentation.component.noteviewer.NoteViewerState
import ru.sdevo09.notes.presentation.model.NotesIntent
import ru.sdevo09.notes.presentation.model.NotesState

@Composable
internal fun NotesContent(state: NotesState.Content, onIntent: (NotesIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeTypography = AshinaTheme.typography
    val viewer = state.note?.takeIf { state.viewing }?.let { NoteViewerState(it.title, it.blocks, state.block, role = when (it.authorRole) {
        NoteAuthorRole.Personal -> NoteViewerRole.Personal
        NoteAuthorRole.Teacher -> NoteViewerRole.Teacher
        NoteAuthorRole.GroupLead -> NoteViewerRole.GroupLead
    }, description = it.description.ifBlank { it.preview }, lessonContext = it.lessonContext) }
    if (viewer != null) {
        NoteViewer(viewer, onIntent = { intent ->
            when (intent) {
                NoteViewerIntent.Back -> onIntent(NotesIntent.Navigation.Back)
                NoteViewerIntent.AttachLesson -> onIntent(NotesIntent.Editor.ShowLessonPicker)
                NoteViewerIntent.Edit -> onIntent(NotesIntent.Editor.BeginEdit)
                is NoteViewerIntent.OpenBlock -> onIntent(NotesIntent.Blocks.OpenBlock(intent.block))
            }
        }, modifier = modifier)
        return
    }
    val display = state.toNotesDisplayState(LocalContext.current.resources)
    if (display == null) {
        NoteList(NoteListState(state.data, state.query, state.selectedTopicId, state.selectedNoteIds, state.searchLoading, state.searchFailed, state.assigningTopic, state.sort), onIntent, modifier)
        return
    }
    if (display.isTopicEditor) {
        val controls = requireNotNull(display.controls)
        TopicEditorScreen(display.title, display.inputValue, controls.canSave,
            onChange = { onIntent(display.onEdit(it)) }, onBack = { onIntent(NotesIntent.Navigation.Back) },
            onSave = { onIntent(controls.save) },
            onDelete = controls.delete?.let { action -> { onIntent(NotesIntent.Navigation.ConfirmDeletion(action)) } },
            modifier = modifier, saveStatus = state.saveStatus)
        return
    }
    val spacing = AshinaTheme.spacing
    Box(modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(spacing.s300),
            contentPadding = PaddingValues(bottom = if (display.secondary != null) 72.dp else spacing.s0)) {
            item {
                val controls = display.controls
                if (controls == null) {
                    Heading(display.title)
                } else {
                    NoteEditorHeader(NoteEditorHeaderState(display.title, controls.canSave, controls.delete != null,
                    saveStatus = if (state.block == null) state.saveStatus else ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus.Ready,
                    deleteBeforeSave = display.deleteBeforeSave, showDelete = state.block == null || controls.delete != null),
                        onIntent = { intent ->
                            when (intent) {
                                NoteEditorHeaderIntent.Back -> onIntent(NotesIntent.Navigation.Back)
                                NoteEditorHeaderIntent.Save -> onIntent(controls.save)
                                NoteEditorHeaderIntent.Delete -> controls.delete?.let { onIntent(NotesIntent.Navigation.ConfirmDeletion(it)) }
                            }
                        })
                }
            }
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
                if (display.isTopicEditor) ru.sdevo09.notes.presentation.component.notescontent.TopicNameField(display.inputValue) { onIntent(display.onEdit(it)) }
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

@Composable
fun TopicEditorScreen(title: String, name: String, canSave: Boolean,
    onChange: (String) -> Unit, onBack: () -> Unit, onSave: () -> Unit,
    onDelete: (() -> Unit)?, modifier: Modifier = Modifier, saveStatus: SaveIconStatus = SaveIconStatus.Ready) {
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(AshinaTheme.spacing.s300)) {
        NoteEditorHeader(NoteEditorHeaderState(title, canSave, onDelete != null && saveStatus != SaveIconStatus.Loading, showDelete = true, saveStatus = saveStatus), onIntent = {
            when (it) {
                NoteEditorHeaderIntent.Back -> onBack()
                NoteEditorHeaderIntent.Save -> onSave()
                NoteEditorHeaderIntent.Delete -> onDelete?.invoke()
            }
        })
        TextInput(TextInputState(stringResource(StudyStrings.string.studyhub_common_name), name,
            singleLine = true, placeholder = "-"), onIntent = onChange)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            EditorActionSurface(Modifier.width(150.dp))
        }
    }
}
