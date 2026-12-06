package ru.sdevo09.schedule.domain.model

data class Schedule(
    val groupId:String,
    val title:String,
    val schedule: List<ScheduleItem>,
    val changes: List<ScheduleChange> = emptyList(),
    /** Server week for the requested period, including days without lessons. */
    val weekNumber: String? = null,
) {
}
