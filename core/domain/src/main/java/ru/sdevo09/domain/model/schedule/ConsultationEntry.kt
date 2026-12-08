package ru.sdevo09.domain.model.schedule

data class ConsultationEntry(
    override val id: String,
    override val timeSlot: TimeSlot,
    override val subjectName: String,
    override val targetGroupId: String,
    override val room: Room,
    val teacherId: String
) : ScheduleEntry()
