package ru.sdevo09.notes.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.*

@Serializable data class NoteDetailsDto(val id: String, val title: String, @SerialName("topic_id") val topicId: String?, @SerialName("lesson_id") val lessonId: String?, val preview: String = "", val pinned: Boolean = false, @SerialName("author_role") val authorRole: String = "personal", @SerialName("lesson_context") val lessonContext: NoteLessonContextDto? = null, val description: String = "", val emoji: String? = null, val updatedAt: Long? = null)
