package ru.sdevo09.domain.model.schedule

abstract class ScheduleEntry {
    abstract val id: String
    abstract val timeSlot: TimeSlot
    abstract val subjectName: String
    abstract val targetGroupId: String
    abstract val room: Room
}
