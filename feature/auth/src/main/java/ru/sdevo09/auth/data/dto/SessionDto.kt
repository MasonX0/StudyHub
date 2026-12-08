package ru.sdevo09.auth.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable data class SessionDto(val userId: Int, val expiresAt: String)
