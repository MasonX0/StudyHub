package ru.sdevo09.chats.domain.model

data class Channel(
    val id: String,
    val name: String,
    val teacher: String,
    val preview: String,      // последнее сообщение/анонс для строки списка
    val updatedAt: Long,      // время последнего апдейта — для сортировки Recent/Oldest
    val priority: Int,        // приоритет — для сортировки Priority
    val pinned: Boolean = false,   // закреплён → всегда сверху в displayed
    val archived: Boolean = false, // в архиве → фильтр по archived
    val topic: String? = null,     // id топика → фильтр по topic
    val unreadCount: Int = 0,      // бейдж непрочитанных в ChannelRow
)