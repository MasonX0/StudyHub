package ru.sdevo09.schedule.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LessonPreviewDto(
    val id: String,
    val discipline: String,
    @SerialName("day_of_week") val dayOfWeek: String,
    val time: String,
    @SerialName("week_number") val weekNumber: String,
    val type: String,
    @SerialName("subgroup_number") val subgroupNumber: Int,
    val lector: String,
    val location: String,
    @SerialName("checked_in") val checkedIn: String? = null,
    @SerialName("note_type") val noteType: String? = null,
    val date: String? = null,
    @SerialName("starts_at") val startsAt: String? = null,
    @SerialName("ends_at") val endsAt: String? = null,
)
