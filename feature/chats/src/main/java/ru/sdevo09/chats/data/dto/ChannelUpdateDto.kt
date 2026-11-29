package ru.sdevo09.chats.data.dto

import kotlinx.serialization.Serializable
import retrofit2.http.*

/** Null fields leave the corresponding property unchanged. */
@Serializable data class ChannelUpdateDto(val ids: Set<String>, val archived: Boolean?, val pinned: Boolean?, val topic: String?, @kotlinx.serialization.SerialName("pin_topic_id") val pinTopicId: String? = null)
