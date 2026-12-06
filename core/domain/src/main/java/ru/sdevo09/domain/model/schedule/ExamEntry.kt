package ru.sdevo09.domain.model.schedule

data class ExamEntry(
    override val id: String,
    override val timeSlot: TimeSlot,
    override val subjectName: String,
    override val targetGroupId: String,
    override val room: Room,
    val teacherId: String,
    val examType: ExamType,
    val consultantId: String?
) : ScheduleEntry()
