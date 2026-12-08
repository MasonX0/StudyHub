package ru.sdevo09.notes.domain.repository

import ru.sdevo09.notes.domain.model.Note
import ru.sdevo09.notes.domain.model.Notebook
import ru.sdevo09.notes.domain.model.Topic

/** Контракт доступа к данным: заметки, блоки и связи с темами и занятиями. */
interface NotesRepository {
    suspend fun load(): Notebook
    suspend fun search(query: String, topicId: String? = null): List<Note>
    /** При [lessonId] = null снимает привязку заметки к занятию. */
    suspend fun setLesson(noteId: String, lessonId: String?)
    /** При [topicId] = null убирает заметки из темы, сохраняя сами заметки. */
    suspend fun assignTopic(noteIds: Set<String>, topicId: String?)
    suspend fun listForLesson(lessonId: String): List<Note>
    suspend fun openNote(id: String): Note
    suspend fun save(note: Note): String
    /** При [pinTopicId] = null меняет закрепление в общем списке, иначе — в указанной теме. */
    suspend fun setPinned(id: String, pinned: Boolean, pinTopicId: String? = null)
    suspend fun deleteNote(id: String)
    suspend fun save(topic: Topic): String
    suspend fun deleteTopic(id: String)
}
