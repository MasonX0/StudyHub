package ru.sdevo09.schedule.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class LessonSubgroupDto(
    val id: String,
    val number: Int,
    val teacher: String,
    val room: String,
)
