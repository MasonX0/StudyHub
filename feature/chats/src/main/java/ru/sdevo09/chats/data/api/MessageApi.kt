package ru.sdevo09.chats.data.api

import retrofit2.http.*
import ru.sdevo09.chats.data.dto.MessageDto
import ru.sdevo09.chats.data.dto.MessageMatchDto
import ru.sdevo09.chats.data.dto.ReactionDto

interface MessageApi {
    @GET("messages/search") suspend fun search(
        @Query("q") query: String,
        @Query("archived") archived: Boolean,
    ): List<MessageMatchDto>
    @GET("channels/{id}/messages") suspend fun list(@Path("id") id: String): List<MessageDto>
    @DELETE("channels/{id}/messages/{message_id}/reaction")
    suspend fun deleteReaction(@Path("id") id: String, @Path("message_id") messageId: String)

    @PUT("channels/{id}/messages/{message_id}/reaction") suspend fun react(
        @Path("id") id: String, @Path("message_id") messageId: String, @Body body: ReactionDto,
    )
}
