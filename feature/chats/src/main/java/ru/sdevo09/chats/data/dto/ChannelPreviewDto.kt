package ru.sdevo09.chats.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.*

@Serializable data class ChannelPreviewDto(
    val id: String, val name: String, val teacher: String, val preview: String,
    @SerialName("updated_at") val updatedAt: Long, val priority: Int, val pinned: Boolean = false,
    val archived: Boolean = false, val topic: String? = null, @SerialName("unread_count") val unreadCount: Int = 0,
)
