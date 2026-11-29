package ru.sdevo09.notes.data.dto

import kotlinx.serialization.Serializable
import retrofit2.http.*

@Serializable data class TopicDto(val id: String, val name: String)
