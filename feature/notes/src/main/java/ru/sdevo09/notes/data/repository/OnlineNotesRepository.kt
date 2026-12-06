package ru.sdevo09.notes.data.repository

import retrofit2.http.*
import ru.sdevo09.notes.data.api.NoteApi
import ru.sdevo09.notes.data.api.NoteBlockApi
import ru.sdevo09.notes.data.api.NoteTopicApi
import ru.sdevo09.notes.data.dto.TopicDto
import ru.sdevo09.notes.data.dto.NoteLessonUpdateDto
import ru.sdevo09.notes.data.dto.NoteTopicAssignmentDto
import ru.sdevo09.notes.data.toDto
import ru.sdevo09.notes.data.toDomain
import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.domain.model.Topic
import ru.sdevo09.notes.domain.repository.NotesRepository

import ru.sdevo09.notes.data.dto.NotePinDto

/** Сетевая реализация контракта [NotesRepository]. */
class OnlineNotesRepository(
    private val notes: NoteApi, private val blocks: NoteBlockApi, private val topics: NoteTopicApi,
) : NotesRepository {
    override suspend fun load() = Notebook(
        notes.list().map { it.toDomain() }, topics.list().map { it.toDomain() },
    )
    override suspend fun search(query: String, topicId: String?) =
        notes.list(query = query, topicId = topicId).map { it.toDomain() }

    override suspend fun setLesson(noteId: String, lessonId: String?) =
        notes.setLesson(noteId, NoteLessonUpdateDto(lessonId))

    override suspend fun assignTopic(noteIds: Set<String>, topicId: String?) =
        notes.assignTopic(NoteTopicAssignmentDto(noteIds, topicId))

    override suspend fun listForLesson(lessonId: String) = notes.list(lessonId).map { it.toDomain() }

    override suspend fun openNote(id: String): Note = notes.get(id).toDomain(blocks.list(id))

    override suspend fun save(note: Note) = notes.save(note.id, note.toDto())
    override suspend fun setPinned(id: String, pinned: Boolean, pinTopicId: String?) = notes.setPinned(id, NotePinDto(pinned, pinTopicId))
    override suspend fun deleteNote(id: String) = notes.delete(id)
    override suspend fun save(topic: Topic) = topics.save(topic.id, TopicDto(topic.id, topic.name))
    override suspend fun deleteTopic(id: String) = topics.delete(id)
}
