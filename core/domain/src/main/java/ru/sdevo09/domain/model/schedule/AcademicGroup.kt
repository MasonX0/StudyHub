package ru.sdevo09.domain.model.schedule

data class AcademicGroup(
    val id: String,
    val name: String,
    val departmentId: String,
    val course: Int,
    val studentIds: List<String>
)
