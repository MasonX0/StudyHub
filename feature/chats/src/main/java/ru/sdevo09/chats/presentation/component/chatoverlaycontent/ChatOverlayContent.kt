package ru.sdevo09.chats.presentation.component
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ru.sdevo09.chats.presentation.component.actionbar.ChatActionBar
import ru.sdevo09.chats.presentation.component.actionbar.ChatActionBarState
import ru.sdevo09.chats.presentation.component.sortsheet.ChatSortSheetContent
import ru.sdevo09.chats.presentation.component.sortsheet.ChatSortSheetState
import ru.sdevo09.chats.presentation.component.topiceditor.ChatTopicEditor
import ru.sdevo09.chats.presentation.component.topiceditor.ChatTopicEditorIntent
import ru.sdevo09.chats.presentation.component.topiceditor.ChatTopicEditorState
import ru.sdevo09.chats.presentation.component.topicfilter.ChatTopicFilterBar
import ru.sdevo09.chats.presentation.component.topicfilter.ChatTopicFilterIntent
import ru.sdevo09.chats.presentation.component.topicfilter.ChatTopicFilterMode
import ru.sdevo09.chats.presentation.component.topicfilter.ChatTopicFilterState
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatOverlay
import ru.sdevo09.chats.presentation.model.ChatSort
import ru.sdevo09.chats.presentation.model.ChatState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialog
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogIntent
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogState
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState

@Composable
internal fun ChatOverlayContent(
    overlay: ChatOverlay,
    state: ChatState.Content?,
    onIntent: (ChatIntent) -> Unit,
) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val close = { onIntent(ChatIntent.DismissOverlay) }
    val selected = state?.selectedTopic
    var draft by rememberSaveable(overlay) {
        mutableStateOf(if (overlay == ChatOverlay.EditTopic) selected?.name.orEmpty() else "")
    }
    val display = overlay.toOverlayDisplayState(LocalContext.current.resources, selected, draft)
    val submit: (ChatIntent) -> Unit = { intent -> close(); onIntent(intent) }
    when (overlay) {
        ChatOverlay.Sort -> AshinaSheet(AshinaSheetState(true), onIntent = { close() }) {
            ChatSortSheetContent(ChatSortSheetState(state?.sort ?: ChatSort.Recent),
                onIntent = onIntent)
        }
        is ChatOverlay.ChannelActions -> Unit
        is ChatOverlay.Reactions -> ReactionPicker(onDismiss = close, onSelect = {
            submit(ChatIntent.React(overlay.messageId, it))
        })
        ChatOverlay.EditTopic -> Dialog(
            onDismissRequest = close,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            ChatTopicEditor(
                ChatTopicEditorState(display.title, draft, display.action != null, display.delete != null),
                modifier = Modifier.fillMaxSize().background(colors.background.secondary)
                    .safeDrawingPadding().padding(themeSpacing.s500),
                onIntent = { intent ->
                    when (intent) {
                        is ChatTopicEditorIntent.Change -> draft = intent.value
                        ChatTopicEditorIntent.Close -> close()
                        ChatTopicEditorIntent.Save -> display.action?.let(submit)
                        ChatTopicEditorIntent.Delete -> display.delete?.let(onIntent)
                    }
                },
            )
        }
        is ChatOverlay.ConfirmArchive, is ChatOverlay.DeleteTopic -> ConfirmationDialog(
            ConfirmationDialogState(display.title, display.message, display.confirmLabel ?: stringResource(StudyLocale.string.studyhub_common_confirm)),
            onIntent = { intent ->
                when (intent) {
                    ConfirmationDialogIntent.Cancel -> close()
                    ConfirmationDialogIntent.Confirm -> display.action?.let(submit)
                }
            },
        )
    }
}
