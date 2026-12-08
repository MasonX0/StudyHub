// Назначение: Компонент интерфейса HasUnsavedDraft для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.utils

import ru.sdevo09.notes.presentation.screen.shared.model.NotesState

internal fun NotesState.Content.hasUnsavedDraft(): Boolean {
    block?.let { draft ->
        val original = note?.blocks?.firstOrNull { it.id == draft.id }
        return original?.let { it != draft }
            ?: (draft.title.isNotBlank() || draft.text.isNotBlank() || !draft.emoji.isNullOrBlank())
    }
    topic?.let { draft ->
        val original = data.topics.firstOrNull { it.id == draft.id }
        return original?.let { it != draft } ?: draft.name.isNotBlank()
    }
    if (viewing) return false
    val draft = note ?: return false
    return originalNote?.let { it != draft }
        ?: (draft.title.isNotBlank() || draft.description.isNotBlank() || draft.blocks.isNotEmpty() ||
            draft.emoji != null || draft.topicId != selectedTopicId)
}
