package ru.sdevo09.chats.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChannelDetailsDto(
    val id: String,
    val name: String,
    val teacher: String,
    val description: String = "",
    @SerialName("can_post") val canPost: Boolean = false,
    @SerialName("member_count") val memberCount: Int? = null,
    @SerialName("typing_until") val typingUntil: Long? = null,
)
