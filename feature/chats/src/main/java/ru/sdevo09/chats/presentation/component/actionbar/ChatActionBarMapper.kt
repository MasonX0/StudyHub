package ru.sdevo09.chats.presentation.component.actionbar
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.chats.presentation.model.ChatState
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState

internal data class ChatActionBarDisplay(
    val title: String,
    val leading: ChatToolbarAction?,
    val trailing: List<ChatToolbarAction>,
    val isCount: Boolean = false,
)

internal data class ChatToolbarAction(val icon: ActionIconState, val intent: ChatActionBarIntent)

internal fun ChatState.Content.toChatActionBarState(): ChatActionBarState? = when {
    assigningTopic -> ChatActionBarState.TopicAssignment
    selected.isNotEmpty() -> ChatActionBarState.Selection(selected.size, archived, when {
        canPin -> PinAction.Pin
        canUnpin -> PinAction.Unpin
        else -> null
    })
    archived -> ChatActionBarState.Archive
    else -> null
}

internal fun ChatActionBarState.toDisplay(localized: Resources): ChatActionBarDisplay {
    val close = ChatToolbarAction(ActionIconState(R.drawable.ic_studyhub_close, localized.getString(StudyLocale.string.studyhub_common_close)), ChatActionBarIntent.Back)
    val back = ChatToolbarAction(ActionIconState(R.drawable.ic_studyhub_back, localized.getString(StudyLocale.string.studyhub_common_back)), ChatActionBarIntent.Back)
    val sort = ChatToolbarAction(ActionIconState(R.drawable.ic_studyhub_chat_filter_sort, localized.getString(StudyLocale.string.studyhub_common_sort)), ChatActionBarIntent.Sort)
    return when (this) {
        ChatActionBarState.Archive -> ChatActionBarDisplay(localized.getString(StudyLocale.string.studyhub_common_archive_title), back, listOf(sort))
        ChatActionBarState.TopicAssignment -> ChatActionBarDisplay(localized.getString(StudyLocale.string.studyhub_common_choose_topic), null, listOf(close))
        is ChatActionBarState.Selection -> {
            val first = if (archived) sort else ChatToolbarAction(
                ActionIconState(R.drawable.ic_studyhub_chat_assign_topic, localized.getString(StudyLocale.string.studyhub_common_add_to_topic)),
                ChatActionBarIntent.AssignTopic,
            )
            val pinAction = when (pin) {
                PinAction.Pin -> ChatToolbarAction(ActionIconState(R.drawable.ic_studyhub_pin, localized.getString(StudyLocale.string.studyhub_common_pin)), ChatActionBarIntent.Pin)
                PinAction.Unpin -> ChatToolbarAction(ActionIconState(R.drawable.ic_studyhub_unpin, localized.getString(StudyLocale.string.studyhub_common_unpin)), ChatActionBarIntent.Unpin)
                null -> null
            }
            val archive = if (archived) ChatToolbarAction(
                ActionIconState(R.drawable.ic_studyhub_restore_archive, localized.getString(StudyLocale.string.studyhub_common_restore_archive)), ChatActionBarIntent.Restore,
            ) else ChatToolbarAction(
                ActionIconState(R.drawable.ic_studyhub_archive_action, localized.getString(StudyLocale.string.studyhub_common_move_archive)), ChatActionBarIntent.Archive,
            )
            ChatActionBarDisplay(count.toString(), close, listOfNotNull(first, pinAction, archive), isCount = true)
        }
    }
}
