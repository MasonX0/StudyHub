// Назначение: Модель состояния NotesState для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.utils

import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.domain.model.Notebook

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
