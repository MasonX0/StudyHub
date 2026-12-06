package ru.sdevo09.chats.data

import ru.sdevo09.chats.data.dto.ChatTopicDto
import ru.sdevo09.chats.domain.model.ChatTopic
import ru.sdevo09.chats.data.dto.MessageMatchDto
import ru.sdevo09.chats.domain.model.MessageMatch

import retrofit2.http.*
import ru.sdevo09.chats.data.dto.MessageDto
import ru.sdevo09.chats.domain.model.Message
import ru.sdevo09.chats.domain.model.MessageRole

internal fun MessageDto.toDomain() = Message(id, author, text, reaction,
    if (role == "group_lead") MessageRole.GroupLead else MessageRole.Teacher, priority, sentAt, avatarUrl)

internal fun ChatTopicDto.toDomain() = ChatTopic(id, name)
internal fun ChatTopic.toDto() = ChatTopicDto(id, name)
internal fun MessageMatchDto.toDomain() = MessageMatch(channelId, message.toDomain())
