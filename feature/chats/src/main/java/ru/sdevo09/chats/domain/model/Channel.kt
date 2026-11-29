package ru.sdevo09.chats.domain.model

data class Channel(
    val id: String, val name: String, val teacher: String, val preview: String,
    val updatedAt: Long, val priority: Int, val pinned: Boolean = false,
    val archived: Boolean = false, val topic: String? = null, val unreadCount: Int = 0,
)
