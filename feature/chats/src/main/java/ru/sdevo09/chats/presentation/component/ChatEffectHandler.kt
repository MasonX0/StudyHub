package ru.sdevo09.chats.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.chats.presentation.model.ChatEffect
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatOverlay
import ru.sdevo09.chats.presentation.model.ChatState
import ru.sdevo09.design_system.effect.EffectHandler

@Composable
internal fun ChatEffectHandler(
    effects: Flow<ChatEffect>,
    state: ChatState,
    onIntent: (ChatIntent) -> Unit,
    onTeacher: (String) -> Unit,
    content: @Composable (String?) -> Unit,
) {
    var overlay by remember { mutableStateOf<ChatOverlay?>(null) }
    EffectHandler(effects) { effect ->
        when (effect) {
            is ChatEffect.ShowOverlay -> overlay = effect.overlay
            ChatEffect.DismissOverlay -> overlay = null
            is ChatEffect.OpenTeacher -> onTeacher(effect.name)
        }
    }
    content((overlay as? ChatOverlay.ChannelActions)?.channelId)
    overlay?.takeUnless { it is ChatOverlay.ChannelActions }?.let {
        ChatOverlayContent(it, state as? ChatState.Content, onIntent)
    }
}
