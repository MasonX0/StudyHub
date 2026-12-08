// Назначение: Навигация блокнота передаёт идентификаторы документов и тем.
package ru.sdevo09.notes.presentation.screen.shared.model

sealed interface NotesEffect {
    data class Feedback(val error: String? = null) : NotesEffect
    sealed interface Navigation : NotesEffect
    data object NavigateBack : Navigation
    data object Deleted : Navigation
    data class OpenEditor(val noteId: String?, val topicId: String?, val pickLesson: Boolean = false, val replaceViewer: Boolean = false) : Navigation
    data class OpenViewer(val noteId: String) : Navigation
    data class OpenTopic(val topicId: String?) : Navigation
}
