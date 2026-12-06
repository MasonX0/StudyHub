package ru.sdevo09.studyhub.navigation.routes

import kotlinx.serialization.Serializable

/** Navigation destination for notes. */
@Serializable internal data class NotesRoute(val lessonId: String? = null, val noteId: String? = null, val lessonTitle: String? = null, val createNote: Boolean = false)
