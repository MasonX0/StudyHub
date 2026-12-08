package ru.sdevo09.notes.data.api

import ru.sdevo09.notes.data.dto.NoteDetailsDto
import ru.sdevo09.notes.data.dto.NotePreviewDto
import ru.sdevo09.notes.data.dto.NoteLessonUpdateDto
import ru.sdevo09.notes.data.dto.NoteTopicAssignmentDto
import ru.sdevo09.notes.data.dto.NoteWriteDto

import ru.sdevo09.notes.data.dto.NotePinDto

interface NoteApi {
    suspend fun list(
        lessonId: String? = null,
        query: String? = null,
        topicId: String? = null,
    ): List<NotePreviewDto>

    suspend fun setLesson(id: String, body: NoteLessonUpdateDto)

    suspend fun assignTopic(body: NoteTopicAssignmentDto)
    suspend fun get(id: String): NoteDetailsDto
    suspend fun save(id: String, body: NoteWriteDto): String
    suspend fun setPinned(id: String, body: NotePinDto)
    suspend fun delete(id: String)
}
