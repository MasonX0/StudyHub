package ru.sdevo09.chats.data

import retrofit2.http.*
import ru.sdevo09.chats.data.dto.MessageDto
import ru.sdevo09.chats.domain.model.Message
import ru.sdevo09.chats.domain.model.MessageRole

internal fun MessageDto.toDomain() = Message(id, author, text, reaction,
    if (role == "group_lead") MessageRole.GroupLead else MessageRole.Teacher, priority, sentAt)
