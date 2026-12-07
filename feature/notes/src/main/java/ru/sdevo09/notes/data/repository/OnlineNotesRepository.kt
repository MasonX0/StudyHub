package ru.sdevo09.notes.data.repository

import ru.sdevo09.notes.data.api.NotebookPin
import ru.sdevo09.notes.data.api.TopicRow
import ru.sdevo09.notes.data.datasource.*
import ru.sdevo09.notes.data.dto.NoteTopicAssignmentDto
import ru.sdevo09.notes.data.toDomain
import ru.sdevo09.notes.data.toDto
import ru.sdevo09.notes.domain.model.*
import ru.sdevo09.notes.domain.repository.NotesRepository

internal class OnlineNotesRepository(
    private val notes: OnlineNoteDataSource,
    private val blocks: OnlineNoteBlockDataSource,
    private val topics: OnlineNoteTopicDataSource,
    private val pins: OnlineNotePinDataSource,
) : NotesRepository {
    override suspend fun load() = Notebook(previews(), topics.topics().map { it.toDomain() })
    override suspend fun search(query: String, topicId: String?) = previews(query = query, topicId = topicId)
    override suspend fun listForLesson(lessonId: String) = previews(lessonId = lessonId)

    private suspend fun previews(lessonId: String? = null, query: String = "", topicId: String? = null): List<Note> {
        val rows = if (topicId == null) notes.previews() else notes.byTopic(topicId)
        val pinned = pins.pins(topicId).toSet()
        return rows.filter {
            (lessonId == null || it.lessonId?.toString() == lessonId) &&
                (it.title.contains(query, true) || it.preview.orEmpty().contains(query, true))
        }.map { it.toDomain(pinned) }
    }

    override suspend fun openNote(id: String) = notes.note(id).toDomain(id, blocks.blocks(id))
    override suspend fun setLesson(noteId: String, lessonId: String?) = notes.link(noteId, lessonId?.toInt())
    override suspend fun assignTopic(noteIds: Set<String>, topicId: String?) =
        topics.assign(NoteTopicAssignmentDto(noteIds, topicId))
    override suspend fun setPinned(id: String, pinned: Boolean, pinTopicId: String?) =
        pins.pin(id, NotebookPin(pinned, pinTopicId?.toInt()))
    override suspend fun deleteNote(id: String) = notes.delete(id)
    override suspend fun deleteTopic(id: String) = topics.delete(id)

    override suspend fun save(note: Note): String {
        if (note.id.toIntOrNull() == null) return notes.create(note.toDto()).toString()
        notes.update(note.id, note.toDto())
        return note.id
    }

    override suspend fun save(topic: Topic): String {
        if (topic.id.toIntOrNull() == null) return topics.create(TopicRow(title = topic.name)).toString()
        topics.rename(topic.id, topic.toDto())
        return topic.id
    }
}
