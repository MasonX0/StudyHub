// Назначение: Список заметок, фильтры и действия выделения.
package ru.sdevo09.notes.presentation.screen.noteslist.components.notescontent

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.notes.presentation.screen.noteslist.components.notelist.NoteList
import ru.sdevo09.notes.presentation.screen.noteslist.model.NoteListState
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState

@Composable
internal fun NotesListBody(
    state: NotesState.Content,
    onIntent: (NotesIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    NoteList(
        NoteListState(
            state.data,
            state.query,
            state.selectedTopicId,
            state.selectedNoteIds,
            state.searchLoading,
            state.searchFailed,
            state.assigningTopic,
            state.sort
        ),
        onIntent,
        modifier
    )
}