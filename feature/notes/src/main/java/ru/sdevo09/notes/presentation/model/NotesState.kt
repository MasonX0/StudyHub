package ru.sdevo09.notes.presentation.model

import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.domain.model.Topic

/** Represents notebook data, editor drafts and request status. */
enum class NoteSort { Newest, Oldest, Title }

internal fun Notebook.pinTargetFor(selectedIds: Set<String>): Boolean? {
    if (selectedIds.isEmpty()) return null
    val selected = notes.filter { it.id in selectedIds }
    if (selected.size != selectedIds.size || selected.any { it.authorRole != NoteAuthorRole.Personal }) return null
    return when {
        selected.none { it.pinned } -> true
        selected.all { it.pinned } -> false
        else -> null
    }
}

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
