package ru.sdevo09.chats.data.api

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import ru.sdevo09.chats.data.dto.ChatTopicDto

interface ChatTopicApi {
    @GET("chat-topics") suspend fun list(): List<ChatTopicDto>
    @PUT("chat-topics/{id}") suspend fun save(@Path("id") id: String, @Body body: ChatTopicDto)
    @DELETE("chat-topics/{id}") suspend fun delete(@Path("id") id: String)
}
