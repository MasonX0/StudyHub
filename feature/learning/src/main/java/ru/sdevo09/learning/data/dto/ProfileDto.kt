package ru.sdevo09.learning.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable data class ProfileDto(val name: String, val group: String, val course: Int,
    @SerialName("weekly_tasks") val weeklyTasks: Int, @SerialName("total_tasks") val totalTasks: Int,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("academic_performance") val academicPerformance: List<AcademicPerformanceDto> = emptyList(),
    @SerialName("semester_progress") val semesterProgress: Float? = null,
    val institute: String? = null,
    val program: String? = null,
    @SerialName("study_form") val studyForm: String? = null,
    val email: String? = null,
)
