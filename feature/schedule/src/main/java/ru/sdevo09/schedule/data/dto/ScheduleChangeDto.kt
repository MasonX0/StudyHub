package ru.sdevo09.schedule.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScheduleChangeDto(
    val id: String,
    @SerialName("lesson_id") val lessonId: String? = null,
    @SerialName("changed_at") val changedAt: Long,
    val summary: String,
)
