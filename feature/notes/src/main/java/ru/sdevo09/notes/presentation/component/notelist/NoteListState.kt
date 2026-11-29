package ru.sdevo09.notes.presentation.component.notelist

import ru.sdevo09.notes.domain.model.Notebook

internal data class NoteListState(val data: Notebook, val query: String, val selectedTopicId: String?,
    val selectedNoteIds: Set<String> = emptySet(),
    val loading: Boolean = false, val failed: Boolean = false,
)
