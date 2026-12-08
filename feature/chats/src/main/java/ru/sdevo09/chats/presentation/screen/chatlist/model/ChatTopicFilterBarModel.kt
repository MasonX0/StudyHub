// Модели ChatTopicFilterBarModel.
package ru.sdevo09.chats.presentation.screen.chatlist.model

import ru.sdevo09.chats.domain.model.ChatTopic
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.pill.PillState

internal enum class ChatTopicFilterMode { Browse, Selection, Assignment }
internal data class ChatTopicFilterState(val topics: List<ChatTopic>, val activeId: String?, val mode: ChatTopicFilterMode, val unavailable: Set<String?> = emptySet())
internal sealed interface ChatTopicFilterIntent {
    data class Select(val id: String?) : ChatTopicFilterIntent
    data class Rename(val id: String) : ChatTopicFilterIntent
    data class Remove(val id: String) : ChatTopicFilterIntent
    data object Edit : ChatTopicFilterIntent
    data object Sort : ChatTopicFilterIntent
}

internal data class ChatTopicChoice(val pill: PillState, val intent: ChatTopicFilterIntent.Select)

internal data class ChatTopicFilterDisplay(
    val choices: List<ChatTopicChoice>,
    val create: ActionIconState,
    val sort: ActionIconState,
)
