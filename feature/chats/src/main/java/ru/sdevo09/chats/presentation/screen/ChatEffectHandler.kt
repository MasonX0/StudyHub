package ru.sdevo09.chats.presentation.screen

import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.molecule.feedbacktoast.TransientFeedbackToast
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
    var saveStatus by remember { mutableStateOf(SaveIconStatus.Ready) }
    var feedback by remember { mutableStateOf<ChatEffect?>(null) }
    var feedbackSequence by remember { mutableIntStateOf(0) }
    val currentState by rememberUpdatedState(state)

    EffectHandler(effects) { effect ->
        when (effect) {
            is ChatEffect.ShowOverlay -> {
                saveStatus = SaveIconStatus.Ready
                overlay = effect.overlay
            }
            is ChatEffect.TopicSaved -> {
                if (overlay == ChatOverlay.CreateTopic || overlay is ChatOverlay.EditTopic) {
                    overlay = ChatOverlay.EditTopic(effect.id)
                    saveStatus = SaveIconStatus.Saved
                }
                feedback = effect
                feedbackSequence++
            }
            is ChatEffect.TopicSaveFailed -> {
                saveStatus = SaveIconStatus.Error
                feedback = effect
                feedbackSequence++
            }
            ChatEffect.DismissOverlay -> overlay = null
            is ChatEffect.OpenTeacher -> onTeacher(effect.name)
        }
    }

    if (overlay != ChatOverlay.CreateTopic && overlay !is ChatOverlay.EditTopic) content()

    overlay?.let {
        ChatOverlayContent(it, currentState as? ChatScreenState.Content, onIntent,
            saveStatus = saveStatus, onStatusChange = { status -> saveStatus = status })
    }
    feedback?.let { result ->
        key(feedbackSequence) {
            val message = (result as? ChatEffect.TopicSaveFailed)?.message
                ?: stringResource(StudyStrings.string.studyhub_common_saved)
            TransientFeedbackToast(message) { feedback = null }
        }
    }
}