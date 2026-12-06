package ru.sdevo09.domain.model.chat

import java.util.Date

data class ChatRoom(
    val id: String,
    val title: String,
    val isGroup: Boolean,
    val createdAt: Date,
    val creatorId: String,
    val participants: List<ChatParticipant>,
    val messages: List<ChatMessage>
)
