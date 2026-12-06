package ru.sdevo09.domain.model.schedule

data class LessonEntry(
    override val id: String,
    override val timeSlot: TimeSlot,
    override val subjectName: String,
    override val targetGroupId: String,
    override val room: Room,
    val teacherId: String,
    val lessonType: LessonType,
    val subgroup: String?
) : ScheduleEntry()
