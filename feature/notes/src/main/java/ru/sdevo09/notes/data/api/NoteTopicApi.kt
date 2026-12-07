package ru.sdevo09.notes.data.api

import retrofit2.http.*
import ru.sdevo09.notes.data.dto.TopicDto

interface NoteTopicApi {
    @GET("note-topics") suspend fun list(): List<TopicDto>
    @PUT("note-topics/{id}") suspend fun save(@Path("id") id: String, @Body body: TopicDto): String
    @DELETE("note-topics/{id}") suspend fun delete(@Path("id") id: String)
}
