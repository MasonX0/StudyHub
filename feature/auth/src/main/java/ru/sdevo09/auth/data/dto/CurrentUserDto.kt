package ru.sdevo09.auth.data.dto

import kotlinx.serialization.Serializable

/** Идентификатор владельца сессии, подтверждённый сервером. */
@Serializable
data class CurrentUserDto(val id: Int)
