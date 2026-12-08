// Назначение: Компонент интерфейса ChatOverlayContent для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.components.overlay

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ru.sdevo09.chats.presentation.screen.chatlist.components.sortsheet.ChatSortSheetContent
import ru.sdevo09.chats.presentation.screen.chatlist.components.topiceditor.ChatTopicEditor
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatOverlay
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSort
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSortSheetState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicEditorIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicEditorState
import ru.sdevo09.chats.presentation.screen.chatlist.utils.toOverlayDisplayState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.saveicon.SaveIconStatus
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialog
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogIntent
import ru.sdevo09.design_system.component.organism.confirmation.ConfirmationDialogState
import ru.sdevo09.design_system.component.organism.emojipicker.EmojiPickerSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheet
import ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState

@Composable
internal fun ChatOverlayContent(
    overlay: ChatOverlay,
    state: ChatListState.Content?,
    onIntent: (ChatListIntent) -> Unit,
    saveStatus: SaveIconStatus,
    onStatusChange: (SaveIconStatus) -> Unit,
) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val close = { onIntent(ChatListIntent.Overlay.Dismiss) }

    val list = state?.list

    // Для EditTopic ищем топик по id из overlay, а не «текущий выбранный»
    val editedTopic = (overlay as? ChatOverlay.EditTopic)
        ?.let { edit -> list?.topics?.firstOrNull { it.id == edit.id } }

    // draft инициализируем из редактируемого топика (CreateTopic — пусто)
    var draft by rememberSaveable(overlay) {
        mutableStateOf(editedTopic?.name.orEmpty())
    }
    val display = overlay.toOverlayDisplayState(LocalContext.current.resources, editedTopic, draft)
    val submit: (ChatListIntent) -> Unit = { intent -> close(); onIntent(intent) }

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
            ru.sdevo09.notes.presentation.screen.shared.components.notescontent.TopicEditorScreen(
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
