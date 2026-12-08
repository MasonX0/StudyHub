// Назначение: Компонент интерфейса ChatEffectHandler для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.flow.Flow
import ru.sdevo09.chats.presentation.screen.chatlist.components.overlay.ChatOverlayContent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListEffect
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatOverlay
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus
import ru.sdevo09.design_system.component.molecule.feedbacktoast.TransientFeedbackToast
import ru.sdevo09.design_system.effect.EffectHandler

@Composable
internal fun ChatEffectHandler(
    effects: Flow<ChatListEffect>,
    state: ChatListState,
    onIntent: (ChatListIntent) -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onTeacher: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    var overlay by remember { mutableStateOf<ChatOverlay?>(null) }
    var saveStatus by remember { mutableStateOf(SaveIconStatus.Ready) }
    var feedback by remember { mutableStateOf<ChatListEffect?>(null) }
    var feedbackSequence by remember { mutableIntStateOf(0) }
    val currentState by rememberUpdatedState(state)

    EffectHandler(effects) { effect ->
        when (effect) {
            is ChatListEffect.ShowOverlay -> {
                saveStatus = SaveIconStatus.Ready
                overlay = effect.overlay
            }
            is ChatListEffect.TopicSaved -> {
                if (overlay == ChatOverlay.CreateTopic || overlay is ChatOverlay.EditTopic) {
                    overlay = ChatOverlay.EditTopic(effect.id)
                    saveStatus = SaveIconStatus.Saved
                }
                feedback = effect
                feedbackSequence++
            }
            is ChatListEffect.TopicSaveFailed -> {
                saveStatus = SaveIconStatus.Error
                feedback = effect
                feedbackSequence++
            }
            ChatListEffect.DismissOverlay -> overlay = null
            is ChatListEffect.NavigateToDetail -> onNavigateToDetail(effect.channelId)
            is ChatListEffect.OpenTeacher -> onTeacher(effect.name)
        }
    }

    if (overlay != ChatOverlay.CreateTopic && overlay !is ChatOverlay.EditTopic) content()

    overlay?.let {
        ChatOverlayContent(it, currentState as? ChatListState.Content, onIntent,
            saveStatus = saveStatus, onStatusChange = { status -> saveStatus = status })
    }
    feedback?.let { result ->
        key(feedbackSequence) {
            val message = (result as? ChatListEffect.TopicSaveFailed)?.message
                ?: stringResource(StudyStrings.string.studyhub_common_saved)
            TransientFeedbackToast(message) { feedback = null }
        }
    }
}
