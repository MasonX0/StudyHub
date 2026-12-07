package ru.sdevo09.notes.data.api

import kotlinx.serialization.Serializable
import retrofit2.http.*
import ru.sdevo09.notes.data.dto.*


@Serializable internal data class TopicRow(val id: Int? = null, val title: String? = null)
@Serializable internal data class PreviewRow(val id: Int, val title: String, val preview: String? = null,
                                             val ownerRole: String? = null, val lessonId: Int? = null, val topicId: Int? = null, val updatedAt: Long? = null, val emoji: String? = null)
@Serializable internal data class NoteRow(val id: Int? = null, val title: String, val content: String? = null,
                                          val emoji: String? = null, val ownerRole: String? = null, val lesson_id: Int? = null, val topicDto: TopicRow? = null, val lessonContext: NoteLessonContextDto? = null, val updatedAt: Long? = null)

/** Personal pin within the selected notebook list. */
@Serializable internal data class NotebookPin(val pinned: Boolean, val scope: Int?)
/** HTTP-контракт для доступа к данным через Retrofit. */
internal interface OnlineNotebookApi {
    @GET("preferences/notes") suspend fun pins(@Query("scope") scope: String?): List<Int>
    @PUT("preferences/notes/{id}") suspend fun pin(@Path("id") id: String, @Body pin: NotebookPin)
    @GET("notes/previews") suspend fun previews(): List<PreviewRow>
    @GET("topics/{id}/notes/previews") suspend fun byTopic(@Path("id") id: String): List<PreviewRow>
    @GET("notes/{id}") suspend fun note(@Path("id") id: String): NoteRow
    @POST("notebook/notes") suspend fun create(@Body note: NoteWriteDto): Int
    @PUT("notebook/notes/{id}") suspend fun update(@Path("id") id: String, @Body note: NoteWriteDto)
    @DELETE("notebook/notes/{id}") suspend fun deleteNote(@Path("id") id: String)
    @GET("notebook/notes/{id}/blocks") suspend fun blocks(@Path("id") id: String): List<BlockDto>
    @PUT("notebook/notes/{id}/lesson") suspend fun link(@Path("id") id: String, @Query("lessonId") lesson: Int?)
    @DELETE("notebook/topics/{id}") suspend fun deleteTopic(@Path("id") id: String)
    @PUT("notebook/topics/{id}") suspend fun renameTopic(@Path("id") id: String, @Body topic: TopicDto)
    @PUT("notebook/assign-topic") suspend fun assignTopic(@Body assignment: NoteTopicAssignmentDto)
    @GET("topics") suspend fun topics(): List<TopicRow>
    @POST("topics") suspend fun createTopic(@Body topic: TopicRow): Int
}
