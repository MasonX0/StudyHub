package ru.sdevo09.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable data class CredentialsDto(val email: String, val password: String)
