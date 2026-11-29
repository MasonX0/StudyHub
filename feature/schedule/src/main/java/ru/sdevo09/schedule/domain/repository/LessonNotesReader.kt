package ru.sdevo09.schedule.domain.repository

import ru.sdevo09.schedule.domain.model.LessonNotePreview

fun interface LessonNotesReader {
    suspend fun listForLesson(lessonId: String): List<LessonNotePreview>
}
