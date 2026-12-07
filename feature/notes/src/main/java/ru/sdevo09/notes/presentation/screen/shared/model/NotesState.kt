// Назначение: Модель состояния NotesState для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.model

import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.domain.model.Topic

/** Represents notebook data, editor drafts and request status. */
enum class NoteSort { Newest, Oldest, Title }

sealed interface NotesState {
    data object Loading : NotesState
    data class Error(val previous: Content?) : NotesState
    data class Content(
        val data: Notebook,
        val query: String = "",
        val note: Note? = null,
        val originalNote: Note? = null,
        val block: Block? = null,
        val topic: Topic? = null,
        val viewing: Boolean = false,
        val selectedTopicId: String? = null,
        val selectedNoteIds: Set<String> = emptySet(),
        val searchLoading: Boolean = false,
        val saveStatus: ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus = ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus.Ready,
        val overlay: NotesOverlay? = null,
        val assigningTopic: Boolean = false,
        val sort: NoteSort = NoteSort.Newest,
        val searchFailed: Boolean = false,
    ) : NotesState
}
