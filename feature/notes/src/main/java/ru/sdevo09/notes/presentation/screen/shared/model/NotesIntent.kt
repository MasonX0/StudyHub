// Назначение: Действия пользователя NotesIntent для блокнота.
package ru.sdevo09.notes.presentation.screen.shared.model

import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Topic

/** Действия пользователя: заметки, блоки и связи с темами и занятиями. */
sealed interface NotesIntent {

    /** Handles screen navigation and session actions. */
    sealed interface Navigation : NotesIntent {
        data object Retry : Navigation
        data object Back : Navigation
        data object Close : Navigation
        data object DismissOverlay : Navigation
        data class ConfirmDeletion(val action: Delete) : Navigation
    }

    /** Handles multi-item selection. */
    sealed interface Selection : NotesIntent {
        data class ToggleNoteSelection(val id: String) : Selection
        data object ClearNoteSelection : Selection
        data class AssignNote(val id: String) : Selection
        data class SetPinned(val pinned: Boolean) : Selection
        data object AssignSelectedNotes : Selection
    }

    /** Handles notebook browsing. */
    sealed interface Notebook : NotesIntent {
        data object Refresh : Notebook
        /** Removes a single note from its topic. */
        data class RemoveFromTopic(val id: String) : Notebook
        data class SetSort(val sort: NoteSort) : Notebook
        data class SetNoteTopic(val id: String?) : Notebook
        data class FilterTopic(val id: String?) : Notebook
        data class Search(val query: String) : Notebook
        data class OpenNote(val note: Note?, val edit: Boolean = false) : Notebook
        data class SetPinned(val id: String, val pinned: Boolean) : Notebook
    }

    /** Handles note editing. */
    sealed interface Editor : NotesIntent {
        data class EditNoteTitle(val title: String) : Editor
        data object BeginEdit : Editor
        data object ShowLessonPicker : Editor
        data class SetNoteLesson(val lessonId: String?) : Editor
        data class EditNoteDescription(val description: String) : Editor
        data object ShowEmojiPicker : Editor
        data class SelectEmoji(val emoji: String?) : Editor
        data object SaveNote : Editor
        data object ShowBlockPicker : Editor
    }

    /** Handles block editing. */
    sealed interface Blocks : NotesIntent {
        data class OpenBlock(val block: Block?) : Blocks
        data class EditBlock(val text: String) : Blocks
        data class EditBlockTitle(val title: String) : Blocks
        data object ShowEmojiPicker : Blocks
        data object SaveBlock : Blocks
    }

    /** Handles topic editing. */
    sealed interface Topics : NotesIntent {
        data class OpenTopic(val topic: Topic?) : Topics
        data class EditTopic(val name: String) : Topics
        data object SaveTopic : Topics
    }

    /** Handles confirmed deletion requests. */
    sealed interface Delete : NotesIntent {
        data class DeleteNote(val id: String) : Delete
        data class DeleteBlock(val id: String) : Delete
        data class DeleteTopic(val id: String) : Delete
    }
}
