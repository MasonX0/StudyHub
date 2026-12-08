// Назначение: Преобразование данных для интерфейса ChatActionBarUtils для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.utils

import android.content.res.Resources
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatActionBarDisplay
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatActionBarIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatActionBarState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatToolbarAction
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatsListState
import ru.sdevo09.chats.presentation.screen.chatlist.model.PinAction
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState

internal fun ChatsListState.toChatActionBarState(): ChatActionBarState? = when {
    assigningTopic -> ChatActionBarState.TopicAssignment
    selectedChannelIds.isNotEmpty() -> ChatActionBarState.Selection(
        canDetach = selectedTopicId != null,
        count = selectedChannelIds.size,
        archived = archived,
        pin = when {
            canPin -> PinAction.Pin
            canUnpin -> PinAction.Unpin
            else -> null
        },
    )
    archived -> ChatActionBarState.Archive
    else -> null
}

// Для экрана: если открыт чат — action bar списка не показываем
internal fun ChatListState.Content.toChatActionBarState(): ChatActionBarState? =
    list.toChatActionBarState()

internal fun ChatActionBarState.toDisplay(localized: Resources): ChatActionBarDisplay {
    val close = ChatToolbarAction(
        ActionIconState(R.drawable.ic_studyhub_close, localized.getString(StudyLocale.string.studyhub_common_close)),
        ChatActionBarIntent.Back,
    )
    val back = ChatToolbarAction(
        ActionIconState(R.drawable.ic_studyhub_back, localized.getString(StudyLocale.string.studyhub_common_back)),
        ChatActionBarIntent.Back,
    )
    val sort = ChatToolbarAction(
        ActionIconState(R.drawable.ic_studyhub_chat_filter_sort, localized.getString(StudyLocale.string.studyhub_common_sort)),
        ChatActionBarIntent.Sort,
    )
    return when (this) {
        ChatActionBarState.Archive -> ChatActionBarDisplay(
            localized.getString(StudyLocale.string.studyhub_common_archive_title), back, listOf(sort),
        )
        ChatActionBarState.TopicAssignment -> ChatActionBarDisplay(
            localized.getString(StudyLocale.string.studyhub_common_choose_topic), null, listOf(close),
        )
        is ChatActionBarState.Selection -> {
            val first = if (archived) sort else ChatToolbarAction(
                ActionIconState(
                    R.drawable.ic_studyhub_chat_assign_topic,
                    localized.getString(StudyLocale.string.studyhub_common_add_to_topic),
                ),
                ChatActionBarIntent.AssignTopic,
            )
            val pinAction = when (pin) {
                PinAction.Pin -> ChatToolbarAction(
                    ActionIconState(R.drawable.ic_studyhub_pin, localized.getString(StudyLocale.string.studyhub_common_pin)),
                    ChatActionBarIntent.Pin,
                )
                PinAction.Unpin -> ChatToolbarAction(
                    ActionIconState(R.drawable.ic_studyhub_unpin, localized.getString(StudyLocale.string.studyhub_common_unpin)),
                    ChatActionBarIntent.Unpin,
                )
                null -> null
            }
            val archiveAction = if (archived) ChatToolbarAction(
                ActionIconState(
                    R.drawable.ic_studyhub_restore_archive,
                    localized.getString(StudyLocale.string.studyhub_common_restore_archive),
                ),
                ChatActionBarIntent.Restore,
            ) else ChatToolbarAction(
                ActionIconState(
                    R.drawable.ic_studyhub_archive_action,
                    glyphSize = 18.dp,
                    description = localized.getString(StudyLocale.string.studyhub_common_move_archive),
                ),
                ChatActionBarIntent.Archive,
            )
            val detach = if (canDetach) ChatToolbarAction(ActionIconState(R.drawable.ic_studyhub_chat_deassign_topic,
                localized.getString(ru.sdevo09.chats.R.string.remove_from_topic)), ChatActionBarIntent.RemoveFromTopic) else null
            ChatActionBarDisplay(count.toString(), close, listOfNotNull(first, detach, pinAction, archiveAction), isCount = true)
        }
    }
}
