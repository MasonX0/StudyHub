package ru.sdevo09.notes.data.datasource

import ru.sdevo09.notes.data.api.*
import ru.sdevo09.notes.data.dto.*

internal class OnlineNoteDataSource(private val api: OnlineNotebookApi) {
    suspend fun previews() = api.previews()
    suspend fun byTopic(id: String) = api.byTopic(id)
    suspend fun note(id: String) = api.note(id)
    suspend fun create(note: NoteWriteDto) = api.create(note)
    suspend fun update(id: String, note: NoteWriteDto) = api.update(id, note)
    suspend fun link(id: String, lesson: Int?) = api.link(id, lesson)
    suspend fun delete(id: String) = api.deleteNote(id)
}
