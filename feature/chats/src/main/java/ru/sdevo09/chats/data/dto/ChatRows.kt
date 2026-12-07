package ru.sdevo09.chats.data.dto

import kotlinx.serialization.Serializable

@Serializable internal data class ChannelRow(val id: Int, val title: String, val name: String? = null,
    val surname: String? = null, val middleName: String? = null, val lastMessage: String? = null, val subject: String? = null)
@Serializable internal data class MessageRow(val id: Int, val text: String, val priority: String? = null, val sentTime: String? = null,
    val author: String? = null, val role: String? = null, val avatarUrl: String? = null, val reaction: String? = null)
@Serializable internal data class Membership(val channelId: Int, val topic: String)
@Serializable internal data class Assignment(val topic: String?, val ids: List<Int>)

/** Per-user state for the channel and its assigned topic. */
@Serializable internal data class ChannelPreference(val id: Int, val archived: Boolean, val pinned: Boolean, val topicPinned: Boolean)
@Serializable internal data class PreferenceUpdate(val ids: List<Int>, val archived: Boolean?, val pinned: Boolean?, val scope: String?)
