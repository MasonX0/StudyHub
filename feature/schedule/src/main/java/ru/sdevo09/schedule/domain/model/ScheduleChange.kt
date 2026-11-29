package ru.sdevo09.schedule.domain.model

data class ScheduleChange(val id: String, val lessonId: String?, val changedAt: Long, val summary: String)
