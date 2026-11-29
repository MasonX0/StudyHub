package ru.sdevo09.notes.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NoteLessonUpdateDto(@SerialName("lesson_id") val lessonId: String?)
