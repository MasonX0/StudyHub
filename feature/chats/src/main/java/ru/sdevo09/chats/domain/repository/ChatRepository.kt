package ru.sdevo09.chats.domain.repository

import ru.sdevo09.chats.domain.model.Channel
import ru.sdevo09.chats.domain.model.ChannelDetails
import ru.sdevo09.chats.domain.model.Message
import ru.sdevo09.chats.domain.model.MessageMatch

import ru.sdevo09.chats.domain.model.ChatTopic

interface ChatRepository {
    suspend fun topics(): List<ChatTopic>
    suspend fun saveTopic(topic: ChatTopic)
    suspend fun deleteTopic(id: String)
    suspend fun channels(archived: Boolean? = null, topicId: String? = null, query: String? = null): List<Channel>
    suspend fun searchMessages(query: String, archived: Boolean): List<MessageMatch>
    suspend fun channelDetails(channelId: String): ChannelDetails
    suspend fun messages(channelId: String): List<Message>
    suspend fun update(ids: Set<String>, archived: Boolean? = null, pinned: Boolean? = null, topic: String? = null, pinTopicId: String? = null)
    suspend fun react(channelId: String, messageId: String, emoji: String?)
}
