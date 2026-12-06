package ru.sdevo09.notes.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NoteWriteDto(
    val title: String,
    @SerialName("topic_id") val topicId: String?,
    @SerialName("lesson_id") val lessonId: String?,
    val blocks: List<BlockDto>,
    val description: String = "",
    val emoji: String? = null,
)
