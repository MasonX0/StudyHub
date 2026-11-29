package ru.sdevo09.notes.data

import ru.sdevo09.notes.domain.model.NoteAuthorRole

internal fun String.toNoteAuthorRole() = when (this) {
    "personal" -> NoteAuthorRole.Personal
    "group_lead" -> NoteAuthorRole.GroupLead
    else -> NoteAuthorRole.Teacher
}
