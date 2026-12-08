// Назначение: При внешнем открытии личной заметки направляет пользователя в редактор.
package ru.sdevo09.notes.presentation.screen.noteviewer

import androidx.lifecycle.SavedStateHandle
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.domain.repository.NotesRepository
import ru.sdevo09.notes.presentation.screen.shared.NotebookViewModel
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState

internal class NoteViewerViewModel(private val repository: NotesRepository, saved: SavedStateHandle) : NotebookViewModel() {
    private val id = requireNotNull(saved.get<String>("noteId"))
    private val openPersonalEditor = saved.get<Boolean>("openPersonalEditor") == true
    init { load() }
    override fun load() = request(null) {
        val note = repository.openNote(id)
        if (openPersonalEditor && note.authorRole == NoteAuthorRole.Personal) {
            effectChannel.trySend(NotesEffect.OpenEditor(id, note.topicId, replaceViewer = true))
        }
        NotesState.Content(Notebook(emptyList(), emptyList()), note = note, originalNote = note, viewing = true)
    }
    override fun handle(intent: NotesIntent, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Blocks.OpenBlock -> change(content.copy(block = intent.block))
            NotesIntent.Notebook.Refresh -> load()
            NotesIntent.Editor.BeginEdit, NotesIntent.Editor.ShowLessonPicker -> if (content.note?.authorRole == NoteAuthorRole.Personal) {
                effectChannel.trySend(NotesEffect.OpenEditor(id, content.note.topicId, intent == NotesIntent.Editor.ShowLessonPicker))
            }
            else -> Unit
        }
    }
}
