package ru.sdevo09.chats.presentation.component
import android.content.res.Resources
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatOverlay

internal data class ChatOverlayDisplayState(
    val title: String,
    val action: ChatIntent? = null,
    val message: String? = null,
    val delete: ChatIntent? = null,
    val confirmLabel: String? = null,
)

internal fun ChatOverlay.toOverlayDisplayState(localized: Resources,
    selected: ru.sdevo09.chats.domain.model.ChatTopic?,
    draft: String,
): ChatOverlayDisplayState {
    val name = draft.trim()
    return when (this) {
        ChatOverlay.Sort -> ChatOverlayDisplayState(localized.getString(StudyLocale.string.studyhub_common_sort))
        ChatOverlay.EditTopic -> ChatOverlayDisplayState(
            title = if (selected == null) localized.getString(StudyLocale.string.studyhub_common_creating_topic) else localized.getString(StudyLocale.string.studyhub_common_editing_topic),
            action = name.takeIf { it.isNotEmpty() && it != selected?.name }?.let { ChatIntent.SaveTopic(selected?.id, it) },
            delete = selected?.let { ChatIntent.ShowOverlay(ChatOverlay.DeleteTopic(it.id)) },
        )
        is ChatOverlay.DeleteTopic -> ChatOverlayDisplayState(localized.getString(StudyLocale.string.studyhub_common_remove_topic_question), ChatIntent.DeleteTopic(id),
            message = localized.getString(StudyLocale.string.studyhub_common_chat_topic_delete_description), confirmLabel = localized.getString(StudyLocale.string.studyhub_common_remove))
        is ChatOverlay.ConfirmArchive -> ChatOverlayDisplayState(
            if (archive) localized.getString(StudyLocale.string.studyhub_common_move_archive_question) else localized.getString(StudyLocale.string.studyhub_common_restore_inbox_question), ChatIntent.Archive(archive))
        is ChatOverlay.ChannelActions -> ChatOverlayDisplayState("")
        is ChatOverlay.Reactions -> ChatOverlayDisplayState(localized.getString(StudyLocale.string.studyhub_common_reactions))
    }
}
