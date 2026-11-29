package ru.sdevo09.domain.model.chat

import java.util.Date

data class SystemMessage(
    override val id: String,
    override val chatId: String,
    override val senderId: String,
    override val timestamp: Date,
    override val isEdited: Boolean,
    override val replyToMessageId: String?,
    val systemEventType: String,
    val targetUserId: String?
) : ChatMessage()
