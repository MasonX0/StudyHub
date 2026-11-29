package ru.sdevo09.schedule.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class LessonDetailsDto(val id: String, val subgroups: List<LessonSubgroupDto>)
