package ru.sdevo09.domain.model.chat

import java.util.Date

abstract class ChatMessage {
    abstract val id: String
    abstract val chatId: String
    abstract val senderId: String
    abstract val timestamp: Date
    abstract val isEdited: Boolean
    abstract val replyToMessageId: String?
}
