package ru.sdevo09.chats.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.chats.presentation.component.common.component.chatoverlaycontent.ChatOverlayContent
import ru.sdevo09.chats.presentation.model.ChatEffect
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatOverlay
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.design_system.effect.EffectHandler

@Composable
internal fun ChatEffectHandler(
    effects: Flow<ChatEffect>,
    state: ChatScreenState,
    onIntent: (ChatIntent) -> Unit,
    onTeacher: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    var overlay by remember { mutableStateOf<ChatOverlay?>(null) }
    val currentState by rememberUpdatedState(state)

    EffectHandler(effects) { effect ->
        when (effect) {
            is ChatEffect.ShowOverlay -> overlay = effect.overlay
            ChatEffect.DismissOverlay -> overlay = null
            is ChatEffect.OpenTeacher -> onTeacher(effect.name)
        }
    }

    if (overlay != ChatOverlay.CreateTopic && overlay !is ChatOverlay.EditTopic) content()

    overlay?.let {
        ChatOverlayContent(it, currentState as? ChatScreenState.Content, onIntent)
    }
}