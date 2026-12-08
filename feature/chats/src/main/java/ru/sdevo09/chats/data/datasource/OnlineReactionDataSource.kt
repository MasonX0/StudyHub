package ru.sdevo09.chats.data.datasource

import ru.sdevo09.chats.data.api.RamazanApi
import ru.sdevo09.chats.data.dto.ReactionDto

internal interface ReactionDataSource {
    suspend fun putReaction(id: String, messageId: String, body: ReactionDto)
    suspend fun deleteReaction(id: String, messageId: String)
}

internal class OnlineReactionDataSource(private val api: RamazanApi) : ReactionDataSource {
    override suspend fun putReaction(id: String, messageId: String, body: ReactionDto) =
        api.putReaction(id, messageId, body)

    override suspend fun deleteReaction(id: String, messageId: String) =
        api.deleteReaction(id, messageId)
}
