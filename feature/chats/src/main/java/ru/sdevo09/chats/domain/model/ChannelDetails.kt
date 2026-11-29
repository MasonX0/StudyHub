package ru.sdevo09.chats.domain.model

data class ChannelDetails(
    val id: String,
    val name: String,
    val teacher: String,
    val description: String,
    val canPost: Boolean,
    val memberCount: Int? = null,
    val typingUntil: Long? = null,
)
