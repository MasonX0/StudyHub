package ru.sdevo09.notes.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NoteTopicAssignmentDto(
    @SerialName("note_ids") val noteIds: Set<String>,
    @SerialName("topic_id") val topicId: String?,
)
