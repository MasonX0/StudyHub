package ru.sdevo09.auth.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable data class SessionDto(@SerialName("user_id") val userId: String, @SerialName("expires_at") val expiresAt: Long)
