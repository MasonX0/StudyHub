package ru.sdevo09.notes.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotePreviewDto(
    val id: String,
    val title: String,
    val preview: String = "",
    val pinned: Boolean = false,
    @SerialName("topic_id") val topicId: String? = null,
    @SerialName("lesson_id") val lessonId: String? = null,
    @SerialName("author_role") val authorRole: String = "personal",
    val updatedAt: Long? = null,
    val emoji: String? = null,
)
