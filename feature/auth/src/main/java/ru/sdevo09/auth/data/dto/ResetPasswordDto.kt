package ru.sdevo09.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable data class ResetPasswordDto(val email: String, val proof: String, val password: String)
