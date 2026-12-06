package ru.sdevo09.chats.data.repository

import retrofit2.http.*
import ru.sdevo09.chats.data.api.ChannelApi
import ru.sdevo09.chats.data.api.MessageApi
import ru.sdevo09.chats.data.dto.ChannelUpdateDto
import ru.sdevo09.chats.data.dto.ReactionDto
import ru.sdevo09.chats.data.toDomain
import ru.sdevo09.chats.domain.model.MessageMatch
import ru.sdevo09.chats.domain.repository.ChatRepository

import ru.sdevo09.chats.data.api.ChatTopicApi
import ru.sdevo09.chats.data.dto.ChatTopicDto
import ru.sdevo09.chats.domain.model.ChatTopic

/** Сетевая реализация контракта [ChatRepository]. */
class OnlineChatRepository(
    private val channels: ChannelApi,
    private val messages: MessageApi,
    private val topics: ChatTopicApi,
) : ChatRepository {
    override suspend fun topics() = topics.list().map { ChatTopic(it.id, it.name) }
    override suspend fun saveTopic(topic: ChatTopic) = topics.save(topic.id, ChatTopicDto(topic.id, topic.name))
    override suspend fun deleteTopic(id: String) = topics.delete(id)
    override suspend fun channels(archived: Boolean?, topicId: String?, query: String?) =
        channels.list(archived, topicId, query).map { it.toDomain() }
    override suspend fun searchMessages(query: String, archived: Boolean) =
        messages.search(query, archived).map { MessageMatch(it.channelId, it.message.toDomain()) }
    override suspend fun channelDetails(channelId: String) = channels.get(channelId).toDomain()
    override suspend fun messages(channelId: String) = messages.list(channelId).map { it.toDomain() }
    override suspend fun update(ids: Set<String>, archived: Boolean?, pinned: Boolean?, topic: String?, pinTopicId: String?) =
        channels.update(ChannelUpdateDto(ids, archived, pinned, topic, pinTopicId))
    override suspend fun react(channelId: String, messageId: String, emoji: String?) =
        if (emoji == null) messages.deleteReaction(channelId, messageId)
        else messages.react(channelId, messageId, ReactionDto(emoji))
}
