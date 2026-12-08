package ru.sdevo09.chats.data.repository

import okhttp3.HttpUrl
import ru.sdevo09.chats.data.datasource.*
import ru.sdevo09.chats.data.dto.*
import ru.sdevo09.chats.data.mapper.*
import ru.sdevo09.chats.domain.model.Channel
import ru.sdevo09.chats.domain.model.ChatTopic
import ru.sdevo09.chats.domain.model.MessageMatch
import ru.sdevo09.chats.domain.repository.ChatRepository

internal class ChatRepositoryImpl(
    private val channelSource: OnlineChannelDataSource,
    private val topicSource: OnlineTopicDataSource,
    private val messageSource: OnlineMessageDataSource,
    private val eventsSource: OnlineMessageEventsDataSource,
    private val reactions: ReactionDataSource,
    private val origin: HttpUrl,
) : ChatRepository {
    override fun messageEvents() = eventsSource.events()
    override suspend fun topics() = topicSource.topics().map { it.toDomain() }
    override suspend fun saveTopic(topic: ChatTopic) = topicSource.save(topic.toDto())
    override suspend fun deleteTopic(id: String) = topicSource.delete(id)

    override suspend fun channels(archived: Boolean?, topicId: String?, query: String?): List<Channel> {
        val preferences = channelSource.preferences().associateBy { it.id }
        val topics = topicSource.memberships().associate { it.channelId to it.topic }
        val term = query.orEmpty().trim()
        return channelSource.channels().map { it.toDomain(preferences[it.id], topics[it.id], topicId != null) }
            .filter { channel ->
                (archived == null || channel.archived == archived) &&
                    (topicId == null || channel.topic == topicId) &&
                    listOf(channel.name, channel.teacher, channel.preview).any { it.contains(term, ignoreCase = true) }
            }
    }

    override suspend fun searchMessages(query: String, archived: Boolean) =
        channels(archived).flatMap { channel ->
            messages(channel.id).filter { it.text.contains(query, ignoreCase = true) }.map { MessageMatch(channel.id, it) }
        }

    override suspend fun channelDetails(channelId: String) = channelSource.channel(channelId).toDetails()
    override suspend fun messages(channelId: String) = messageSource.messages(channelId).map { it.toDomain(origin) }

    override suspend fun update(ids: Set<String>, archived: Boolean?, pinned: Boolean?, topic: String?, pinTopicId: String?) {
        val channelIds = ids.map(String::toInt)
        if (topic != null || (archived == null && pinned == null)) topicSource.assign(Assignment(topic, channelIds))
        if (archived != null || pinned != null) channelSource.updatePreferences(PreferenceUpdate(channelIds, archived, pinned, pinTopicId))
    }

    override suspend fun react(channelId: String, messageId: String, emoji: String?) {
        if (emoji == null) reactions.deleteReaction(channelId, messageId)
        else reactions.putReaction(channelId, messageId, ReactionDto(emoji))
    }
}
