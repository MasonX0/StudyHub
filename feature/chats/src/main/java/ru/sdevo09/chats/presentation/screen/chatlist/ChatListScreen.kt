// Компонент ChatListScreen.
package ru.sdevo09.chats.presentation.screen.chatlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.design_system.AshinaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    onNavigateToDetail: (String) -> Unit,
    onBarVisibilityChange: (Boolean) -> Unit,
    viewModel: ChatListViewModel = org.koin.compose.viewmodel.koinViewModel(),
    onTeacher: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = remember(state) {
        when (val s = state) {
            is ChatListState.Content -> s
            is ChatListState.Loading -> s.previous
            is ChatListState.Error -> s.previous
        }
    }
    val reserveBottomBarSpace = context?.list?.archived != true
    SideEffect { onBarVisibilityChange(reserveBottomBarSpace) }
    var contextChannelId by remember { mutableStateOf<String?>(null) }

    ChatEffectHandler(viewModel.effects, state, viewModel::dispatch, onNavigateToDetail, onTeacher) {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = AshinaTheme.colorScheme.background.secondary,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    (state as? ChatListState.Content)?.let { ChatListHeader(it, viewModel::dispatch) }
                },
            ) { innerPadding ->
                PullToRefreshBox(
                    modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding),
                    isRefreshing = state is ChatListState.Loading,
                    onRefresh = { viewModel.dispatch(ChatListIntent.RetryLoad) },
                ) {
                    ChatListContent(
                        state = state,
                        context = context,
                        send = viewModel::dispatch,
                        contextChannelId = contextChannelId,
                        onContextChannelChange = { contextChannelId = it },
                        reserveBottomBarSpace = reserveBottomBarSpace,
                    )
                }
            }
            if (contextChannelId != null) {
                Box(Modifier.matchParentSize().background(AshinaTheme.colorScheme.other.brandNavy.copy(alpha = .22f)))
            }
        }
    }
}
