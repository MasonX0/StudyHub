package ru.sdevo09.chats.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.*

@Serializable data class MessageDto(val id: String, val author: String, val text: String, val reaction: String? = null,
    @SerialName("author_role") val role: String = "teacher",
    val priority: Int = 0,
    @SerialName("sent_at") val sentAt: Long? = null, val avatarUrl: String? = null,
)
