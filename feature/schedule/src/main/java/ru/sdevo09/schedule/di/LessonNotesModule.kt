package ru.sdevo09.schedule.di

import org.koin.dsl.module
import ru.sdevo09.notes.domain.model.NoteLessonOption
import ru.sdevo09.notes.domain.repository.NoteLessonPickerSource
import ru.sdevo09.schedule.domain.repository.ScheduleRepository
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.domain.repository.NotesRepository
import ru.sdevo09.schedule.domain.model.LessonNotePreview
import ru.sdevo09.schedule.domain.model.NoteType
import ru.sdevo09.schedule.domain.repository.LessonNotesReader

/** Connects lesson details and the notebook lesson picker. */
val lessonNotesModule = module {
    single<NoteLessonPickerSource> {
        val schedule = get<ScheduleRepository>()
        NoteLessonPickerSource { userId, date ->
            schedule.getSchedule(userId, date).schedule.map {
                NoteLessonOption(it.id, it.discipline, listOf(it.time, it.location).filter(String::isNotBlank).joinToString(" · "))
            }
        }
    }
    single<LessonNotesReader> {
        val repository = get<NotesRepository>()
        LessonNotesReader { lessonId ->
            repository.listForLesson(lessonId).map { note ->
                val type = when (note.authorRole) {
                    NoteAuthorRole.Teacher -> NoteType.LECTOR
                    NoteAuthorRole.GroupLead -> NoteType.GROUP_LEADER
                    NoteAuthorRole.Personal -> NoteType.USER
                }
                LessonNotePreview(note.id, note.title, note.preview, type)
            }
        }
    }
}
