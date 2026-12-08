package ru.sdevo09.notes.data

import ru.sdevo09.notes.domain.model.Topic
import ru.sdevo09.notes.data.dto.TopicDto

import ru.sdevo09.notes.data.dto.BlockDto
import ru.sdevo09.notes.data.dto.NoteWriteDto
import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note

internal fun Note.toDto() = NoteWriteDto(
    title = title,
    description = description,
    emoji = emoji,
    topicId = topicId,
    lessonId = lessonId,
    blocks = blocks.map { it.toDto() },
)

internal fun Topic.toDto() = TopicDto(id, name)

private fun Block.toDto() = BlockDto(id, text, title, emoji)
