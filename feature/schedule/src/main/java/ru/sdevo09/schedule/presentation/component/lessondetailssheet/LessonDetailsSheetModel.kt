package ru.sdevo09.schedule.presentation.component.lessondetailssheet

import ru.sdevo09.schedule.presentation.model.LessonType
import ru.sdevo09.schedule.presentation.component.lessonnoterow.LessonNoteRowState
import ru.sdevo09.schedule.presentation.component.lessonteacherrow.LessonTeacherRowState

import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

internal data class LessonSheetState(
    val title: String,
    val time: String,
    val date: String?,
    val type: String,
    val appearance: LessonType,
    val room: String?,
    val rows: List<LessonTeacherRowState>,
    val notes: List<LessonNoteRowState>,
    val notesFailed: Boolean,
    val status: String?,
    val retry: ScheduleIntent.Lesson.RetryLesson?,
    val addNote: ScheduleIntent.Lesson.AddNote?,
    val lessonId: String = "",
)
