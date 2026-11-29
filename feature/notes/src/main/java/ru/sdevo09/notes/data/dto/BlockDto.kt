package ru.sdevo09.notes.data.dto

import kotlinx.serialization.Serializable
import retrofit2.http.*

@Serializable data class BlockDto(val id: String, val text: String, val title: String = "", val emoji: String? = null)
