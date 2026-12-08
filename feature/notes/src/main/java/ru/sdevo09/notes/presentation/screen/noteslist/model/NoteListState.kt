// Назначение: Модель состояния NoteListState для блокнота.
package ru.sdevo09.notes.presentation.screen.noteslist.model

import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.domain.model.Topic
import ru.sdevo09.notes.presentation.screen.shared.model.NoteSort

internal data class NoteListState(val data: Notebook, val query: String, val selectedTopicId: String?,
    val selectedNoteIds: Set<String> = emptySet(),
    val loading: Boolean = false, val failed: Boolean = false,
    val assigningTopic: Boolean = false, val sort: NoteSort = NoteSort.Newest,
)

internal data class NoteListTopic(val topic: Topic?, val pill: PillState)

internal data class NoteListCard(val note: Note, val card: NoteCardState, val startsUnpinnedGroup: Boolean)

internal data class NoteListDisplay(val topics: List<NoteListTopic>, val notes: List<NoteListCard>, val empty: String?)
