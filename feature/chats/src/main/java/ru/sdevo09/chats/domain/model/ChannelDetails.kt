package ru.sdevo09.chats.domain.model

data class ChannelDetails(
    val id: String,
    val name: String,
    val teacher: String,
    val description: String,   // описание канала (в хедере/деталях)
    val canPost: Boolean,      // может ли текущий юзер писать (для ReadOnlyFooter)
    val memberCount: Int? = null,  // участники — в ChannelHeader
    val typingUntil: Long? = null, // до какого времени кто-то печатает (WS)
)