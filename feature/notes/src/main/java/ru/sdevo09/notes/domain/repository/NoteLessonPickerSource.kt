package ru.sdevo09.notes.domain.repository

import java.time.LocalDate
import ru.sdevo09.notes.domain.model.NoteLessonOption

fun interface NoteLessonPickerSource {
    suspend fun list(userId: String, date: LocalDate): List<NoteLessonOption>
}
