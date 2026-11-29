package ru.sdevo09.notes.domain.repository

import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.domain.model.Topic

interface NotesRepository {
    suspend fun load(): Notebook
    suspend fun search(query: String, topicId: String? = null): List<Note>
    suspend fun setLesson(noteId: String, lessonId: String?)
    suspend fun assignTopic(noteIds: Set<String>, topicId: String?)
    suspend fun listForLesson(lessonId: String): List<Note>
    suspend fun openNote(id: String): Note
    suspend fun save(note: Note)
    suspend fun setPinned(id: String, pinned: Boolean, pinTopicId: String? = null)
    suspend fun deleteNote(id: String)
    suspend fun save(topic: Topic)
    suspend fun deleteTopic(id: String)
}
