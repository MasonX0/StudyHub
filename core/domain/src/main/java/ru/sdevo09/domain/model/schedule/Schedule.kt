package ru.sdevo09.domain.model.schedule

import java.util.Date

data class Schedule(
    val id: String,
    val groupId: String,
    val semester: Int,
    val academicYear: String,
    val createdAt: Date,
    val entries: List<ScheduleEntry>
)
