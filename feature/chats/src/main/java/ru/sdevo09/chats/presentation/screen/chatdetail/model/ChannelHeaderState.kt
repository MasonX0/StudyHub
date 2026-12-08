// Модели ChannelHeaderState.
package ru.sdevo09.chats.presentation.screen.chatdetail.model

internal data class ChannelHeaderState(val title: String, val teacher: String, val memberCount: Int?)

internal enum class ChannelHeaderIntent { Back, OpenChannel, OpenTeacher }
