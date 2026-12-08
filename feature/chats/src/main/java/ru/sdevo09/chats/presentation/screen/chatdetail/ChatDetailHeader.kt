// Компонент ChatDetailHeader.
package ru.sdevo09.chats.presentation.screen.chatdetail

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.chats.presentation.screen.chatdetail.components.channelheader.ChannelHeader
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChannelHeaderIntent
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChannelHeaderState
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailIntent
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailState
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun ChatDetailHeader(chat: ChatDetailState, send: (ChatDetailIntent) -> Unit) {
    val details = when (chat) {
        is ChatDetailState.Content -> chat.channelDetails
        is ChatDetailState.Loading -> chat.previous?.channelDetails
        is ChatDetailState.Error -> chat.previous?.channelDetails
    } ?: return
    val spacing = AshinaTheme.spacing
    Box(Modifier.fillMaxWidth().padding(horizontal = spacing.s500).padding(top = spacing.s300)) {
        ChannelHeader(
            ChannelHeaderState(details.name, details.teacher, details.memberCount),
            onIntent = { intent ->
                when (intent) {
                    ChannelHeaderIntent.OpenChannel -> send(ChatDetailIntent.OpenTeacher(details.name))
                    ChannelHeaderIntent.Back -> send(ChatDetailIntent.NavigateBack)
                    ChannelHeaderIntent.OpenTeacher -> send(ChatDetailIntent.OpenTeacher(details.teacher))
                }
            },
        )
    }
}
