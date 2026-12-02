package ru.sdevo09.chats.presentation.component

import android.content.res.Resources
import ru.sdevo09.chats.domain.model.ChatTopic
import ru.sdevo09.design_system.R as StudyLocale

import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatOverlay

internal data class ChatOverlayDisplayState(
    val title: String,
    val action: ChatIntent? = null,
    val message: String? = null,
    val delete: ChatIntent? = null,
    val confirmLabel: String? = null,
)

internal fun ChatOverlay.toOverlayDisplayState(
    localized: Resources,
    selected: ChatTopic?,
    draft: String,
): ChatOverlayDisplayState {
    val name = draft.trim()
    return when (this) {
        ChatOverlay.Sort -> ChatOverlayDisplayState(
            localized.getString(StudyLocale.string.studyhub_common_sort),
        )

        ChatOverlay.CreateTopic -> ChatOverlayDisplayState(
            title = localized.getString(StudyLocale.string.studyhub_common_creating_topic),
            action = name
                .takeIf { it.length in 1..255 }
                ?.let { ChatIntent.Topics.Create(it) },
        )

        is ChatOverlay.EditTopic -> ChatOverlayDisplayState(
            title = localized.getString(StudyLocale.string.studyhub_common_editing_topic),
            action = name
                .takeIf { it.length in 1..255 && it != selected?.name }
                ?.let { ChatIntent.Topics.Rename(id, it) },
            delete = ChatIntent.Topics.OpenDelete(id),
        )

        is ChatOverlay.DeleteTopic -> ChatOverlayDisplayState(
            title = localized.getString(StudyLocale.string.studyhub_common_remove_topic_question),
            action = ChatIntent.Topics.Delete(id),
            message = localized.getString(StudyLocale.string.studyhub_common_chat_topic_delete_description),
            confirmLabel = localized.getString(StudyLocale.string.studyhub_common_remove),
        )

        is ChatOverlay.ConfirmArchive -> ChatOverlayDisplayState(
            title = if (archive) {
                localized.getString(StudyLocale.string.studyhub_common_move_archive_question)
            } else {
                localized.getString(StudyLocale.string.studyhub_common_restore_inbox_question)
            },
            action = ChatIntent.Selection.SetArchived(archive),
        )

        is ChatOverlay.Reactions -> ChatOverlayDisplayState(
            localized.getString(StudyLocale.string.studyhub_common_reactions),
        )
    }
}