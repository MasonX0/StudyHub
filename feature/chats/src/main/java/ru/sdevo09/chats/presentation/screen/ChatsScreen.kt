package ru.sdevo09.chats.presentation.screen

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.sdevo09.chats.presentation.component.ChatEffectHandler
import ru.sdevo09.chats.presentation.component.ChatsContent
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.chats.presentation.viewmodel.ChatViewModel
import ru.sdevo09.design_system.component.organism.navigation.ScreenSlide

@Composable
fun ChatsScreen(
    viewModel: ChatViewModel,
    onTeacher: (String) -> Unit,
    reserveBottomBarSpace: Boolean = true,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = remember(state) {
        when (val s = state) {
            is ChatScreenState.Content -> s
            is ChatScreenState.Loading -> s.previous
            is ChatScreenState.Error -> s.previous
        }
    }
    val frame = remember(state, context) { ChatScreenFrame(state, context) }

    // Локальное состояние для меню канала — НЕ через ViewModel

    var contextChannelId by remember { mutableStateOf<String?>(null) }

    ChatEffectHandler(viewModel.effects, state, viewModel::dispatch, onTeacher) {
        ScreenSlide(
            state = frame,
            depth = { it.depth },
            screenKey = { it.key },
        ) { f ->
            ChatsContent(
                state = f.state,
                context = f.content,
                send = viewModel::dispatch,
                contextChannelId = contextChannelId,
                onContextChannelChange = { contextChannelId = it },
                reserveBottomBarSpace = reserveBottomBarSpace,
            )
        }
    }
}

private data class ChatScreenFrame(
    val state: ChatScreenState,
    val content: ChatScreenState.Content?,
) {
    val depth: Int
        get() = (if (content?.list?.archived == true) 1 else 0) +
                (if (content?.openChannelId != null) 1 else 0)
    val key: Any
        get() = (content?.list?.archived == true) to content?.openChannelId
}