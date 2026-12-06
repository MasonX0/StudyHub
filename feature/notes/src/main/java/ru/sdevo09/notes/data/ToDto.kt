package ru.sdevo09.notes.data

import ru.sdevo09.notes.data.dto.BlockDto
import ru.sdevo09.notes.data.dto.NoteWriteDto
import ru.sdevo09.notes.domain.model.Note

internal fun Note.toDto() = NoteWriteDto(
    title = title,
    description = description,
    emoji = emoji,
    topicId = topicId,
    lessonId = lessonId,
    blocks = blocks.map { BlockDto(it.id, it.text, it.title, it.emoji) },
)
