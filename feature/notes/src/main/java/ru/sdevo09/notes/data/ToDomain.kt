package ru.sdevo09.notes.data

import retrofit2.http.*
import ru.sdevo09.notes.data.dto.BlockDto
import ru.sdevo09.notes.data.dto.NoteDetailsDto
import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.NoteLessonContext

internal fun NoteDetailsDto.toDomain(blocks: List<BlockDto>) =
    Note(id, title, blocks.map { Block(it.id, it.text, it.title, it.emoji) }, topicId, lessonId, preview, pinned,
        authorRole.toNoteAuthorRole(), lessonContext?.let { NoteLessonContext(it.title, it.date, it.room) }, description, emoji = emoji, updatedAt = updatedAt)
