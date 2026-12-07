package ru.sdevo09.chats.presentation.component.common.component.chatoverlaycontent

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
import ru.sdevo09.design_system.component.organism.emojipicker.EmojiPickerSheet
import ru.sdevo09.chats.presentation.component.chatslist.component.sortsheet.ChatSortSheetContent
import ru.sdevo09.chats.presentation.component.chatslist.component.sortsheet.ChatSortSheetState
import ru.sdevo09.chats.presentation.component.common.component.chatoverlaycontent.toOverlayDisplayState
import ru.sdevo09.chats.presentation.component.chatslist.component.topiceditor.ChatTopicEditor
import ru.sdevo09.chats.presentation.component.chatslist.component.topiceditor.ChatTopicEditorIntent
import ru.sdevo09.chats.presentation.component.chatslist.component.topiceditor.ChatTopicEditorState
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatOverlay
import ru.sdevo09.chats.presentation.model.ChatSort
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialog
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogIntent
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogState
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState

@Composable
internal fun ChatOverlayContent(
    overlay: ChatOverlay,
    state: ChatScreenState.Content?,
    onIntent: (ChatIntent) -> Unit,
    saveStatus: SaveIconStatus,
    onStatusChange: (SaveIconStatus) -> Unit,
) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val close = { onIntent(ChatIntent.Overlay.Dismiss) }

    val list = state?.list

    // Для EditTopic ищем топик по id из overlay, а не «текущий выбранный»
    val editedTopic = (overlay as? ChatOverlay.EditTopic)
        ?.let { edit -> list?.topics?.firstOrNull { it.id == edit.id } }

    // draft инициализируем из редактируемого топика (CreateTopic — пусто)
    var draft by rememberSaveable(overlay) {
        mutableStateOf(editedTopic?.name.orEmpty())
    }
    val display = overlay.toOverlayDisplayState(LocalContext.current.resources, editedTopic, draft)
    val submit: (ChatIntent) -> Unit = { intent -> close(); onIntent(intent) }

    when (overlay) {
        ChatOverlay.Sort -> AshinaSheet(AshinaSheetState(true), onIntent = { close() }) {
            ChatSortSheetContent(
                ChatSortSheetState(list?.sort ?: ChatSort.Recent),
                onIntent = onIntent,
            )
        }

        ChatOverlay.CreateTopic, is ChatOverlay.EditTopic -> {
            val saving = saveStatus == SaveIconStatus.Loading
            val back = { if (!saving) close() }
            androidx.activity.compose.BackHandler(onBack = back)
            ru.sdevo09.notes.presentation.component.notescontent.TopicEditorScreen(
                title = display.title, name = draft, canSave = display.action != null,
                saveStatus = saveStatus,
                onChange = {
                    if (!saving) {
                        draft = it
                        onStatusChange(SaveIconStatus.Ready)
                    }
                },
                onBack = back,
                onSave = {
                    display.action?.let { action ->
                        onStatusChange(SaveIconStatus.Loading)
                        onIntent(action)
                    }
                },
                onDelete = display.delete?.let { action -> { if (!saving) onIntent(action) } },
                modifier = Modifier.fillMaxSize().background(colors.background.secondary)
                    .safeDrawingPadding().padding(themeSpacing.s500),
            )
        }

        is ChatOverlay.Reactions -> EmojiPickerSheet(
            title = androidx.compose.ui.res.stringResource(ru.sdevo09.design_system.R.string.studyhub_common_reactions),
            onDismiss = close,
            onSelect = { emoji ->
                submit(ChatIntent.Chat.ToggleReaction(overlay.messageId, emoji))
            },
        )

        is ChatOverlay.DeleteTopic,
        is ChatOverlay.ConfirmArchive -> ConfirmationDialog(
            ConfirmationDialogState(
                display.title,
                display.message,
                display.confirmLabel ?: stringResource(StudyLocale.string.studyhub_common_confirm),
            ),
            onIntent = { intent ->
                when (intent) {
                    ConfirmationDialogIntent.Cancel -> close()
                    ConfirmationDialogIntent.Confirm -> display.action?.let(submit)
                }
            },
        )
    }
}