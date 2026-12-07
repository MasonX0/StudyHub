// Компонент ChatDetailScreen.
package ru.sdevo09.chats.presentation.screen.chatdetail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailEffect
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailIntent
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.molecule.feedbacktoast.TransientFeedbackToast
import ru.sdevo09.design_system.component.organism.emojipicker.EmojiPickerSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    onBack: () -> Unit,
    onTeacher: (String) -> Unit,
    viewModel: ChatDetailViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var reactionId by rememberSaveable { mutableStateOf<String?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val navigateBack by rememberUpdatedState(onBack)
    val openTeacher by rememberUpdatedState(onTeacher)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ChatDetailEffect.NavigateBack -> navigateBack()
                is ChatDetailEffect.OpenTeacher -> openTeacher(effect.name)
                is ChatDetailEffect.ShowReactions -> reactionId = effect.messageId
                is ChatDetailEffect.Feedback -> feedback = effect.message
            }
        }
    }
    LifecycleStartEffect(viewModel) {
        viewModel.dispatch(ChatDetailIntent.SetVisible(true))
        onStopOrDispose { viewModel.dispatch(ChatDetailIntent.SetVisible(false)) }
    }
    BackHandler { viewModel.dispatch(ChatDetailIntent.NavigateBack) }
    Scaffold(
        containerColor = AshinaTheme.colorScheme.background.secondary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { ChatDetailHeader(state, viewModel::dispatch) },
    ) { innerPadding ->
        PullToRefreshBox(
            modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding),
            isRefreshing = state is ChatDetailState.Loading,
            onRefresh = { viewModel.dispatch(ChatDetailIntent.RetryLoad) },
        ) { ChatDetailContent(state, viewModel::dispatch) }
    }
    reactionId?.let { id ->
        EmojiPickerSheet(
            title = stringResource(R.string.studyhub_common_reactions),
            onDismiss = { reactionId = null },
            onSelect = { emoji ->
                reactionId = null
                viewModel.dispatch(ChatDetailIntent.ToggleReaction(id, emoji))
            },
        )
    }
    feedback?.let { TransientFeedbackToast(it) { feedback = null } }
}
