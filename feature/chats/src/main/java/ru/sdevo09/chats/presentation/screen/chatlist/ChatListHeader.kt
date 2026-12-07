// Компонент ChatListHeader.
package ru.sdevo09.chats.presentation.screen.chatlist

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.R as FeatureStrings
import ru.sdevo09.chats.presentation.screen.chatlist.components.actionbar.ChatActionBar
import ru.sdevo09.chats.presentation.screen.chatlist.components.topicfilter.ChatTopicFilterBar
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatActionBarIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterMode
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterState
import ru.sdevo09.chats.presentation.screen.chatlist.utils.toChatActionBarState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.molecule.search.SearchField
import ru.sdevo09.design_system.component.molecule.search.SearchFieldIntent
import ru.sdevo09.design_system.component.molecule.search.SearchFieldState

@Composable
internal fun ChatListHeader(content: ChatListState.Content, send: (ChatListIntent) -> Unit) {
    val list = content.list
    val spacing = AshinaTheme.spacing
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.s500)
            .padding(top = if (list.archived) spacing.s0 else spacing.s300),
        verticalArrangement = Arrangement.spacedBy(spacing.s200),
    ) {
        content.toChatActionBarState()?.let { bar ->
            ChatActionBar(bar, onIntent = { intent ->
                send(when (intent) {
                    ChatActionBarIntent.Back -> ChatListIntent.NavigateBack
                    ChatActionBarIntent.Sort -> ChatListIntent.List.OpenSort
                    ChatActionBarIntent.RemoveFromTopic -> ChatListIntent.Selection.RemoveFromTopic
                    ChatActionBarIntent.AssignTopic -> ChatListIntent.Selection.StartTopicAssignment
                    ChatActionBarIntent.Pin -> ChatListIntent.Selection.SetPinned(true)
                    ChatActionBarIntent.Unpin -> ChatListIntent.Selection.SetPinned(false)
                    ChatActionBarIntent.Archive -> ChatListIntent.Selection.OpenArchiveConfirm(true)
                    ChatActionBarIntent.Restore -> ChatListIntent.Selection.OpenArchiveConfirm(false)
                })
            })
        }

        if (!list.archived && list.selectedChannelIds.isEmpty()) {
            Row(
                Modifier.height(68.dp),
                horizontalArrangement = Arrangement.spacedBy(spacing.s200),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SearchField(
                    SearchFieldState(
                        list.query,
                        stringResource(FeatureStrings.string.chats_search_hint),
                        showClose = list.query.isNotBlank(),
                    ),
                    onIntent = { intent ->
                        when (intent) {
                            is SearchFieldIntent.Change -> {
                                send(ChatListIntent.List.SetQuery(intent.query))
                            }
                            SearchFieldIntent.Submit -> send(ChatListIntent.List.SetQuery(list.query))
                            SearchFieldIntent.Close -> send(ChatListIntent.List.SetQuery(""))
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                ActionIcon(
                    ActionIconState(
                        ru.sdevo09.design_system.R.drawable.ic_studyhub_archive_action,
                        stringResource(FeatureStrings.string.chats_archive),
                        glyphSize = 18.dp,
                    ),
                    onIntent = { send(ChatListIntent.List.SwitchTab(true)) },
                )
            }
        }

        if (!list.archived) {
            val mode = when {
                list.assigningTopic -> ChatTopicFilterMode.Assignment
                list.selectedChannelIds.isEmpty() -> ChatTopicFilterMode.Browse
                else -> ChatTopicFilterMode.Selection
            }
            val selectedTopicIds = list.selectedChannels
                .map { it.topic }
                .distinct()
                .singleOrNull()
                ?.let { setOf(it) }
                .orEmpty()
            ChatTopicFilterBar(
                ChatTopicFilterState(list.topics, list.selectedTopicId, mode, selectedTopicIds),
                onIntent = { intent ->
                    when (intent) {
                        is ChatTopicFilterIntent.Select -> {
                            if (list.assigningTopic) {
                                intent.id?.let { send(ChatListIntent.Selection.AssignTopic(it)) }
                            } else {
                                send(ChatListIntent.List.FilterByTopic(intent.id))
                            }
                        }
                        ChatTopicFilterIntent.Edit ->
                            send(ChatListIntent.Topics.OpenCreate)
                        is ChatTopicFilterIntent.Rename -> send(ChatListIntent.Topics.OpenEdit(intent.id))
                        is ChatTopicFilterIntent.Remove -> send(ChatListIntent.Topics.OpenDelete(intent.id))
                        ChatTopicFilterIntent.Sort -> send(ChatListIntent.List.OpenSort)
                    }
                },
            )
        }
    }
}
