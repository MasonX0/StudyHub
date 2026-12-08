package ru.sdevo09.notes.data

import ru.sdevo09.notes.data.api.*
import ru.sdevo09.notes.data.dto.*
import ru.sdevo09.notes.domain.model.Topic

private fun role(value: String?) = when (value) {
    "TEACHER" -> "teacher"
    "STUDENT_LEADER", "GROUP_LEADER" -> "group_lead"
    else -> "personal"
}

internal fun PreviewRow.toDomain(pins: Set<Int>) = NotePreviewDto(
    id.toString(), title, preview.orEmpty(), pinned = id in pins, topicId = topicId?.toString(),
    lessonId = lessonId?.toString(), authorRole = role(ownerRole), updatedAt = updatedAt, emoji = emoji,
).toDomain()

internal fun NoteRow.toDomain(noteId: String, blocks: List<BlockDto>) = NoteDetailsDto(
    noteId, title, topicDto?.id?.toString(), lesson_id?.toString(), content.orEmpty(),
    lessonContext = lessonContext, authorRole = role(ownerRole), description = content.orEmpty(),
    emoji = emoji, updatedAt = updatedAt,
).toDomain(blocks)

internal fun TopicRow.toDomain() = Topic(requireNotNull(id).toString(), title.orEmpty())
