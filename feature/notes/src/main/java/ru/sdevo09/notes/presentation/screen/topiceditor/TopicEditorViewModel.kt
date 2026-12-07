// Назначение: Редактор темы загружает, сохраняет и удаляет выбранную тему.
package ru.sdevo09.notes.presentation.screen.topiceditor

import androidx.lifecycle.SavedStateHandle
import java.util.UUID
import ru.sdevo09.notes.domain.model.Topic
import ru.sdevo09.notes.domain.repository.NotesRepository
import ru.sdevo09.notes.presentation.screen.shared.NotebookViewModel
import ru.sdevo09.notes.presentation.screen.shared.model.NotesIntent
import ru.sdevo09.notes.presentation.screen.shared.model.NotesState

internal class TopicEditorViewModel(private val repository: NotesRepository, private val saved: SavedStateHandle) : NotebookViewModel() {
    init { load() }
    override fun load() = request(null) {
        val data = repository.load()
        val topic = saved.get<String>("topicId")?.let { id -> data.topics.first { it.id == id } }
            ?: Topic(UUID.randomUUID().toString(), "")
        NotesState.Content(data, topic = topic)
    }
    override fun handle(intent: NotesIntent, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Topics -> handleTopics(intent, content)
            is NotesIntent.Delete.DeleteTopic -> delete(content) { repository.deleteTopic(intent.id) }
            else -> Unit
        }
    }

    private fun handleTopics(intent: NotesIntent.Topics, content: NotesState.Content) {
        when (intent) {
            is NotesIntent.Topics.OpenTopic -> Unit
            is NotesIntent.Topics.EditTopic -> change(content.copy(topic = content.topic?.copy(name = intent.name)))
            NotesIntent.Topics.SaveTopic -> content.topic?.takeIf { it.name.isNotBlank() }?.let { draft ->
                val normalized = draft.copy(name = draft.name.trim())
                updateEditor(content) {
                    val savedTopic = normalized.copy(id = repository.save(normalized))
                    saved["topicId"] = savedTopic.id
                    val topics = content.data.topics
                    val updated = if (topics.any { it.id == savedTopic.id }) {
                        topics.map { if (it.id == savedTopic.id) savedTopic else it }
                    } else topics + savedTopic
                    content.copy(topic = savedTopic, data = content.data.copy(topics = updated))
                }
            }
        }
    }

}
