package ru.sdevo09.chats.domain.model

data class Message(val id: String, val author: String, val text: String, val reaction: String? = null,
    val role: MessageRole = MessageRole.Teacher, val priority: Int = 0, val sentAt: Long? = null, val avatarUrl: String? = null,)
