// Назначение: Список заметок управляет поиском, фильтрами, закреплением и групповым выбором.
package ru.sdevo09.notes.presentation.screen.noteslist

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.sdevo09.notes.domain.model.NoteAuthorRole
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.domain.repository.NotesRepository
import ru.sdevo09.notes.presentation.screen.shared.NotebookViewModel
import ru.sdevo09.notes.presentation.screen.shared.model.NotesEffect
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState
import ru.sdevo09.notes.presentation.screen.shared.utils.pinTargetFor

internal class NotesListViewModel(private val repository: NotesRepository) : NotebookViewModel() {
    private var searchJob: Job? = null
    private var notebookNeedsRefresh = false

    init { load() }
    override fun load() = request(null) { NotesState.Content(repository.load()) }
    override fun retry(previous: NotesState.Content?) {
        if (previous != null && notebookNeedsRefresh) persist(previous) {} else super.retry(previous)
    }

    override fun handle(intent: NotesIntent, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Notebook -> handleNotebook(intent, content)
            is NotesIntent.Selection -> handleSelection(intent, content)
            is NotesIntent.Topics.OpenTopic -> effectChannel.trySend(NotesEffect.OpenTopic(intent.topic?.id))
            is NotesIntent.Delete.DeleteNote -> persist(content) { repository.deleteNote(intent.id) }
            else -> Unit
        }
    }

    private fun handleNotebook(intent: NotesIntent.Notebook, content: NotesState.Content) {
        when (intent) {
            NotesIntent.Notebook.Refresh -> if (content.note == null && content.topic == null) persist(content) {}
            is NotesIntent.Notebook.SetSort -> change(content.copy(sort = intent.sort))
            is NotesIntent.Notebook.SetNoteTopic -> if (content.selectedNoteIds.isNotEmpty()) {
                val allowed = if (intent.id == null) {
                    !content.assigningTopic && content.selectedTopicId != null
                } else {
                    content.assigningTopic && intent.id != content.selectedTopicId &&
                        content.data.topics.any { it.id == intent.id } &&
                        content.data.notes.any { it.id in content.selectedNoteIds && it.topicId != intent.id }
                }
                if (allowed) persist(content) { repository.assignTopic(content.selectedNoteIds, intent.id) }
            }
            is NotesIntent.Notebook.RemoveFromTopic -> if (content.selectedTopicId != null) {
                persist(content) { repository.assignTopic(setOf(intent.id), null) }
            }
            is NotesIntent.Notebook.FilterTopic -> search(content.copy(selectedTopicId = intent.id))
            is NotesIntent.Notebook.Search -> search(content.copy(query = intent.query))
            is NotesIntent.Notebook.OpenNote -> {
                val note = intent.note
                if (note == null || note.authorRole == NoteAuthorRole.Personal) {
                    effectChannel.trySend(NotesEffect.OpenEditor(note?.id, content.selectedTopicId))
                } else effectChannel.trySend(NotesEffect.OpenViewer(note.id))
            }
            is NotesIntent.Notebook.SetPinned -> persist(content) { repository.setPinned(intent.id, intent.pinned, content.selectedTopicId) }
        }
    }

    private fun handleSelection(intent: NotesIntent.Selection, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Selection.ToggleNoteSelection -> {
                val selected = content.selectedNoteIds
                if (content.data.notes.any { it.id == intent.id && it.authorRole == NoteAuthorRole.Personal }) {
                    change(content.copy(selectedNoteIds = if (intent.id in selected) selected - intent.id else selected + intent.id))
                }
            }
            NotesIntent.Selection.ClearNoteSelection -> change(content.copy(selectedNoteIds = emptySet(), assigningTopic = false))
            is NotesIntent.Selection.AssignNote -> if (content.data.notes.any { it.id == intent.id && it.authorRole == NoteAuthorRole.Personal }) {
                change(content.copy(selectedNoteIds = setOf(intent.id), assigningTopic = true))
            }
            is NotesIntent.Selection.SetPinned -> {
                if (content.assigningTopic || content.data.pinTargetFor(content.selectedNoteIds) != intent.pinned) return
                persist(content) {
                    // Each pin is a separate request. Reload actual flags on retry after a partial write.
                    notebookNeedsRefresh = true
                    for (id in content.selectedNoteIds) {
                        repository.setPinned(id, intent.pinned, content.selectedTopicId)
                    }
                }
            }
            NotesIntent.Selection.AssignSelectedNotes -> if (content.selectedNoteIds.isNotEmpty()) {
                change(content.copy(assigningTopic = true))
            }
        }
    }

    private fun persist(previous: NotesState.Content, keepSelection: Boolean = false, action: suspend () -> Unit) {
        searchJob?.cancel()
        request(previous) {
        action()
        val data = repository.load()
        val selectedTopicId = previous.selectedTopicId?.takeIf { id -> data.topics.any { it.id == id } }
        val notes = if (previous.query.isBlank() && selectedTopicId == null) data.notes
            else repository.search(previous.query.trim(), selectedTopicId)
        notebookNeedsRefresh = false
        NotesState.Content(
            data.copy(notes = notes),
            query = previous.query,
            selectedTopicId = selectedTopicId,
            sort = previous.sort,
            selectedNoteIds = if (keepSelection) previous.selectedNoteIds.intersect(notes.map { it.id }.toSet()) else emptySet(),
            assigningTopic = keepSelection && notes.any { it.id in previous.selectedNoteIds },
        )
    }

    }

    private fun search(content: NotesState.Content) {
        searchJob?.cancel()
        change(content.copy(selectedNoteIds = emptySet(), searchLoading = true, searchFailed = false))
        searchJob = viewModelScope.launch {
            try {
                if (content.query.isNotBlank()) delay(250)
                val notes = repository.search(content.query.trim(), content.selectedTopicId)
                val current = state.value as? NotesState.Content ?: return@launch
                change(current.copy(data = current.data.copy(notes = notes), searchLoading = false))
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                val current = state.value as? NotesState.Content ?: return@launch
                change(current.copy(searchLoading = false, searchFailed = true))
            }
        }
    }

}
