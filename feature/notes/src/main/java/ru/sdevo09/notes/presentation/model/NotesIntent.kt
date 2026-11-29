package ru.sdevo09.notes.presentation.model

import ru.sdevo09.notes.domain.model.Block
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Topic

sealed interface NotesIntent {
    data object Retry : NotesIntent
    data object Back : NotesIntent
    data class ShowNoteMenu(val id: String) : NotesIntent
    data object ShowTopics : NotesIntent
    data object DismissOverlay : NotesIntent
    data class SetNoteTopic(val id: String?) : NotesIntent
    data class EditNoteTitle(val title: String) : NotesIntent
    sealed interface Delete : NotesIntent
    data class AskDelete(val action: Delete) : NotesIntent
    data class ToggleNoteSelection(val id: String) : NotesIntent
    data object ClearNoteSelection : NotesIntent
    data object AssignSelectedNotes : NotesIntent
    data class FilterTopic(val id: String?) : NotesIntent
    data class Search(val query: String) : NotesIntent
    data class OpenNote(val note: Note?, val edit: Boolean = false) : NotesIntent
    data object BeginEdit : NotesIntent
    data object ShowLessonPicker : NotesIntent
    data class SetNoteLesson(val lessonId: String?) : NotesIntent
    data class EditNoteDescription(val description: String) : NotesIntent
    data object SaveNote : NotesIntent
    data class PinNote(val id: String, val pinned: Boolean) : NotesIntent
    data class DeleteNote(val id: String) : Delete
    data object ShowBlockPicker : NotesIntent
    data class OpenBlock(val block: Block?) : NotesIntent
    data class EditBlock(val text: String) : NotesIntent
    data class EditBlockTitle(val title: String) : NotesIntent
    data object ShowEmojiPicker : NotesIntent
    data class EditBlockEmoji(val emoji: String) : NotesIntent
    data object SaveBlock : NotesIntent
    data class DeleteBlock(val id: String) : Delete
    data class OpenTopic(val topic: Topic?) : NotesIntent
    data class EditTopic(val name: String) : NotesIntent
    data object SaveTopic : NotesIntent
    data class DeleteTopic(val id: String) : Delete
    data object Close : NotesIntent
}
