package ru.sdevo09.notes.presentation.model

import ru.sdevo09.notes.domain.model.Note

sealed interface NotesEffect {
    data class NoteMenu(val note: Note) : NotesEffect
    data object ConfirmDiscard : NotesEffect
    data class ConfirmDelete(val action: NotesIntent.Delete) : NotesEffect
    data class PickTopic(val options: List<Pair<String, String?>>, val selectedId: String?) : NotesEffect
    data class PickEmoji(val selected: String?) : NotesEffect
    data object PickBlock : NotesEffect
    data class PickLesson(val load: suspend (java.time.LocalDate) -> List<ru.sdevo09.notes.domain.model.NoteLessonOption>, val attached: Boolean) : NotesEffect
    data object DismissOverlay : NotesEffect
    data object NavigateBack : NotesEffect
}
