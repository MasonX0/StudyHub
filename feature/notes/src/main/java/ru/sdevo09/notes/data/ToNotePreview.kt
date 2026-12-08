package ru.sdevo09.notes.data

import ru.sdevo09.notes.data.dto.NoteDetailsDto
import ru.sdevo09.notes.data.dto.NotePreviewDto

internal fun NoteDetailsDto.toNotePreview() =
    NotePreviewDto(id, title, preview, pinned, topicId, lessonId, authorRole, emoji = emoji, updatedAt = updatedAt)
