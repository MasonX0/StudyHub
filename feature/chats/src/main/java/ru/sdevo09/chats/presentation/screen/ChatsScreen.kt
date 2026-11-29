package ru.sdevo09.chats.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.core.module.dsl.viewModel
import ru.sdevo09.chats.presentation.component.ChatEffectHandler
import ru.sdevo09.chats.presentation.component.ChatsContent
import ru.sdevo09.chats.presentation.viewmodel.ChatViewModel
import ru.sdevo09.chats.presentation.model.ChatState
import ru.sdevo09.design_system.component.organism.navigation.ScreenSlide

@Composable
fun ChatsScreen(viewModel: ChatViewModel, onTeacher: (String) -> Unit, reserveBottomBarSpace: Boolean = true) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var previous by remember { mutableStateOf<ChatState.Content?>(null) }
    val frame = state
    val current = frame as? ChatState.Content
    SideEffect { if (current != null) previous = current }
    val context = when (frame) {
        is ChatState.Content -> frame
        is ChatState.Loading -> frame.previous ?: previous
        is ChatState.Error -> frame.previous ?: previous
    }
    val display = ChatScreenFrame(frame, context)
    ChatEffectHandler(viewModel.effects, state, viewModel::dispatch, onTeacher) { contextId ->
        ScreenSlide(display, depth = { it.depth }, screenKey = { it.key }) {
            ChatsContent(it.state, viewModel::dispatch, contextId, reserveBottomBarSpace)
        }
    }
}

private data class ChatScreenFrame(val state: ChatState, val content: ChatState.Content?) {
    val depth: Int get() = (if (content?.archived == true) 1 else 0) + (if (content?.open != null) 1 else 0)
    val key: Any get() = (content?.archived == true) to content?.open
}