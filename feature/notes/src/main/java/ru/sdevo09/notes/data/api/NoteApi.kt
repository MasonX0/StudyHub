package ru.sdevo09.notes.data.api

import retrofit2.http.*
import ru.sdevo09.notes.data.dto.NoteDetailsDto
import ru.sdevo09.notes.data.dto.NotePreviewDto
import ru.sdevo09.notes.data.dto.NoteLessonUpdateDto
import ru.sdevo09.notes.data.dto.NoteTopicAssignmentDto
import ru.sdevo09.notes.data.dto.NoteWriteDto

import ru.sdevo09.notes.data.dto.NotePinDto

interface NoteApi {
    @GET("notes")
    suspend fun list(
        @Query("lesson_id") lessonId: String? = null,
        @Query("query") query: String? = null,
        @Query("topic_id") topicId: String? = null,
    ): List<NotePreviewDto>

    @PUT("notes/{id}/lesson")
    suspend fun setLesson(@Path("id") id: String, @Body body: NoteLessonUpdateDto)

    @PUT("notes/topic")
    suspend fun assignTopic(@Body body: NoteTopicAssignmentDto)
    @GET("notes/{id}") suspend fun get(@Path("id") id: String): NoteDetailsDto
    @PUT("notes/{id}") suspend fun save(@Path("id") id: String, @Body body: NoteWriteDto): String
    @PUT("notes/{id}/pin") suspend fun setPinned(@Path("id") id: String, @Body body: NotePinDto)
    @DELETE("notes/{id}") suspend fun delete(@Path("id") id: String)
}
