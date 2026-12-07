package ru.sdevo09.chats.data.api

import retrofit2.http.*
import ru.sdevo09.chats.data.dto.*

internal interface RamazanApi {
    @GET("preferences/channels") suspend fun preferences(): List<ChannelPreference>
    @PUT("preferences/channels") suspend fun updatePreferences(@Body update: PreferenceUpdate)
    @GET("chat-topics/memberships") suspend fun memberships(): List<Membership>
    @PUT("chat-topics/memberships") suspend fun assign(@Body assignment: Assignment)
    @GET("channels") suspend fun channels(): List<ChannelRow>
    @GET("channels/{id}") suspend fun channel(@Path("id") id: String): ChannelRow
    @GET("channels/{id}/messages") suspend fun messages(@Path("id") id: String): List<MessageRow>
    @GET("chat-topics") suspend fun topics(): List<ChatTopicDto>
    @PUT("chat-topics/{id}") suspend fun saveTopic(@Path("id") id: String, @Body topic: ChatTopicDto)
    @DELETE("chat-topics/{id}") suspend fun deleteTopic(@Path("id") id: String)

    @PUT("channels/{id}/messages/{messageId}/reaction")
    suspend fun putReaction(@Path("id") id: String, @Path("messageId") messageId: String, @Body body: ReactionDto)

    @DELETE("channels/{id}/messages/{messageId}/reaction")
    suspend fun deleteReaction(@Path("id") id: String, @Path("messageId") messageId: String)
}
