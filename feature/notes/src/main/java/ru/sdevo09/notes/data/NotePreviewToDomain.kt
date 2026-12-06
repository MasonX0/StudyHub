package ru.sdevo09.notes.data

import ru.sdevo09.notes.data.dto.NotePreviewDto
import ru.sdevo09.notes.domain.model.Note

internal fun NotePreviewDto.toDomain() = Note(
    id, title, emptyList(), topicId, lessonId, preview, pinned, authorRole.toNoteAuthorRole(), updatedAt = updatedAt, emoji = emoji,
)
