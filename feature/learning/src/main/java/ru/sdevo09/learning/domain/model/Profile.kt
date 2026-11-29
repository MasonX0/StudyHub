package ru.sdevo09.learning.domain.model

data class Profile(val name: String, val group: String, val course: Int, val weeklyTasks: Int, val totalTasks: Int,
    val avatarUrl: String? = null,
    val academicPerformance: List<AcademicPerformance> = emptyList(),
    val semesterProgress: Float? = null,
    val institute: String? = null,
    val program: String? = null,
    val studyForm: String? = null,
    val email: String? = null,
)
