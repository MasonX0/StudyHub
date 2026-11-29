package ru.sdevo09.auth.domain.model

data class Session(val userId: String, val cookie: String, val expiresAt: Long)
