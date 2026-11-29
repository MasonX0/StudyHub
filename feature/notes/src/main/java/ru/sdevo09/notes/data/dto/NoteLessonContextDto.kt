package ru.sdevo09.notes.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class NoteLessonContextDto(val title: String, val date: String? = null, val room: String? = null)
