package ru.sdevo09.schedule.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ScheduleDto(@SerialName("group_id") val groupId: String, val title: String, val lessons: List<LessonPreviewDto>,
    val changes: List<ScheduleChangeDto> = emptyList(),
)
