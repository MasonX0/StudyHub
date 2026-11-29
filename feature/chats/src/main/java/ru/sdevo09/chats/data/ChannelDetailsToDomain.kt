package ru.sdevo09.chats.data

import ru.sdevo09.chats.data.dto.ChannelDetailsDto
import ru.sdevo09.chats.domain.model.ChannelDetails

internal fun ChannelDetailsDto.toDomain() = ChannelDetails(id, name, teacher, description, canPost, memberCount, typingUntil)
