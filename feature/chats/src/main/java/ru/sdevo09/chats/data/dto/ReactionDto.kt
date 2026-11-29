package ru.sdevo09.chats.data.dto

import kotlinx.serialization.Serializable
import retrofit2.http.*

@Serializable data class ReactionDto(val emoji: String)
