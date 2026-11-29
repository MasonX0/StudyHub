package ru.sdevo09.notes.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class NotePinDto(val pinned: Boolean, @kotlinx.serialization.SerialName("pin_topic_id") val pinTopicId: String? = null)
