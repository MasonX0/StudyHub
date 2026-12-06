package ru.sdevo09.notes.presentation.model

import ru.sdevo09.notes.domain.model.Note

/** Dialog or sheet currently presented by the notebook. */
sealed interface NotesOverlay {
    data class NoteMenu(val note: Note, val canDetach: Boolean) : NotesOverlay
    data object ConfirmDiscard : NotesOverlay
    data class ConfirmDelete(val action: NotesIntent.Delete) : NotesOverlay
    data class PickTopic(val options: List<Pair<String, String?>>, val selectedId: String?) : NotesOverlay
    data class PickEmoji(val target: Target, val selected: String?) : NotesOverlay {
        enum class Target { Note, Block }
    }
    data object PickBlock : NotesOverlay
    data class PickLesson(val attached: Boolean) : NotesOverlay
}
