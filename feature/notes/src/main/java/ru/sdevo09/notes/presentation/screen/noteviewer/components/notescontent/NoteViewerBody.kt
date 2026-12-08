// Назначение: Просмотр заметки и переход к выбранному блоку.
package ru.sdevo09.notes.presentation.screen.noteviewer.components.notescontent

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.presentation.screen.noteviewer.components.noteviewer.NoteViewer
import ru.sdevo09.notes.presentation.screen.noteviewer.model.NoteViewerIntent
import ru.sdevo09.notes.presentation.screen.noteviewer.model.NoteViewerRole
import ru.sdevo09.notes.presentation.screen.noteviewer.model.NoteViewerState
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState

@Composable
internal fun NoteViewerBody(state: NotesState.Content, onIntent: (NotesIntent) -> Unit, modifier: Modifier = Modifier) {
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
    }

}
