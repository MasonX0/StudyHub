package ru.sdevo09.chats.data

import retrofit2.http.*
import ru.sdevo09.chats.data.dto.ChannelPreviewDto
import ru.sdevo09.chats.domain.model.Channel

internal fun ChannelPreviewDto.toDomain() = Channel(id, name, teacher, preview, updatedAt, priority, pinned, archived, topic, unreadCount)
