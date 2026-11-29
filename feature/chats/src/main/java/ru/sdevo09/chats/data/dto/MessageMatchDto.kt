package ru.sdevo09.chats.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.*

@Serializable data class MessageMatchDto(@SerialName("channel_id") val channelId: String, val message: MessageDto)
