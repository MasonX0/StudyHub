package ru.sdevo09.chats.data.api

import retrofit2.http.*
import ru.sdevo09.chats.data.dto.ChannelPreviewDto
import ru.sdevo09.chats.data.dto.ChannelDetailsDto
import ru.sdevo09.chats.data.dto.ChannelUpdateDto

interface ChannelApi {
    @GET("channels")
    suspend fun list(
        @Query("archived") archived: Boolean? = null,
        @Query("topic_id") topicId: String? = null,
        @Query("query") query: String? = null,
    ): List<ChannelPreviewDto>

    @GET("channels/{id}") suspend fun get(@Path("id") id: String): ChannelDetailsDto

    @PATCH("channels") suspend fun update(@Body body: ChannelUpdateDto)
}
