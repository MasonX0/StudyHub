// Назначение: Преобразование данных для интерфейса ChatTopicFilterBarUtils для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.utils

import android.content.res.Resources
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicChoice
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterDisplay
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterMode
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatsListState
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.component.atom.pill.PillState
import ru.sdevo09.design_system.component.state.InteractionState

// Фабрика под новый стейт
internal fun ChatsListState.toTopicFilterState(
    mode: ChatTopicFilterMode,
    unavailable: Set<String?> = emptySet(),
): ChatTopicFilterState = ChatTopicFilterState(
    topics = topics,
    activeId = selectedTopicId,
    mode = mode,
    unavailable = unavailable,
)

internal fun ChatTopicFilterState.toDisplay(localized: Resources): ChatTopicFilterDisplay {
    val values = listOf(null to localized.getString(StudyLocale.string.studyhub_common_all)) +
            topics.map { it.id to it.name }
    val choices = values.map { (id, text) ->
        val interaction = when {
            mode == ChatTopicFilterMode.Assignment && (id == null || id in unavailable) -> InteractionState.Disabled
            mode == ChatTopicFilterMode.Selection -> InteractionState.Disabled
            id == activeId -> InteractionState.Selected
            else -> InteractionState.Default
        }
        ChatTopicChoice(PillState(text, interaction = interaction, squared = true), ChatTopicFilterIntent.Select(id))
    }
    return ChatTopicFilterDisplay(
        choices,
        ActionIconState(
            DesignR.drawable.ic_studyhub_topic_create,
            localized.getString(StudyLocale.string.studyhub_common_topic),
            ActionIconStyle.Subtle,
            interaction = if (mode != ChatTopicFilterMode.Browse) InteractionState.Disabled else InteractionState.Default,
        ),
        ActionIconState(
            DesignR.drawable.ic_studyhub_chat_filter_sort,
            localized.getString(StudyLocale.string.studyhub_common_sort),
            ActionIconStyle.Surface,
            interaction = if (mode != ChatTopicFilterMode.Selection) InteractionState.Default else InteractionState.Disabled,
        ),
    )
}
