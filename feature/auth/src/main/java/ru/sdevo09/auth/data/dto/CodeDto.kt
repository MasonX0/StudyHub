package ru.sdevo09.auth.data.dto

import kotlinx.serialization.Serializable

@Serializable data class CodeDto(val email: String, val code: String)
