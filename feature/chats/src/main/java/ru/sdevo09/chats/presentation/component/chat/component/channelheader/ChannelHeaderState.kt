package ru.sdevo09.chats.presentation.component.chat.component.channelheader

internal data class ChannelHeaderState(val title: String, val teacher: String, val memberCount: Int?)

internal enum class ChannelHeaderIntent { Back, OpenChannel, OpenTeacher }
