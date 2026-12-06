package ru.sdevo09.chats.presentation.component.chatslist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.presentation.component.chatslist.component.channelactionpopup.ChannelActionPopupState
import ru.sdevo09.chats.presentation.component.chatslist.component.channelactionpopup.ChannelActionPopup
import ru.sdevo09.chats.R as FeatureStrings
import ru.sdevo09.chats.presentation.component.chatslist.component.actionbar.ChatActionBar
import ru.sdevo09.chats.presentation.component.chatslist.component.actionbar.ChatActionBarIntent
import ru.sdevo09.chats.presentation.component.chatslist.component.actionbar.toChatActionBarState
import ru.sdevo09.chats.presentation.component.chatslist.component.archivecallout.ArchiveCallout
import ru.sdevo09.chats.presentation.component.chatslist.component.archivecallout.toArchiveCalloutState
import ru.sdevo09.chats.presentation.component.chatslist.component.channelrow.ChannelRow
import ru.sdevo09.chats.presentation.component.chatslist.component.channelrow.ChannelRowIntent
import ru.sdevo09.chats.presentation.component.chatslist.component.searchresult.ChatSearchResultRow
import ru.sdevo09.chats.presentation.component.chatslist.component.topicfilter.ChatTopicFilterBar
import ru.sdevo09.chats.presentation.component.chatslist.component.topicfilter.ChatTopicFilterIntent
import ru.sdevo09.chats.presentation.component.chatslist.component.topicfilter.ChatTopicFilterMode
import ru.sdevo09.chats.presentation.component.chatslist.component.topicfilter.ChatTopicFilterState
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState
import ru.sdevo09.design_system.component.molecule.search.SearchField
import ru.sdevo09.design_system.component.molecule.search.SearchFieldIntent
import ru.sdevo09.design_system.component.molecule.search.SearchFieldState

@Composable
internal fun ChatsListSection(
    content: ChatScreenState.Content,
    send: (ChatIntent) -> Unit,
    contextChannelId: String?,
    onContextChannelChange: (String?) -> Unit,
    reserveBottomBarSpace: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val stroke = AshinaTheme.stroke
    val resources = LocalContext.current.resources
    val list = content.list

    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
        // ActionBar
        content.toChatActionBarState()?.let { bar ->
            ChatActionBar(bar, onIntent = { intent ->
                send(when (intent) {
                    ChatActionBarIntent.Back -> ChatIntent.NavigateBack
                    ChatActionBarIntent.Sort -> ChatIntent.List.OpenSort
                    ChatActionBarIntent.RemoveFromTopic -> ChatIntent.Selection.RemoveFromTopic
                    ChatActionBarIntent.AssignTopic -> ChatIntent.Selection.StartTopicAssignment
                    ChatActionBarIntent.Pin -> ChatIntent.Selection.SetPinned(true)
                    ChatActionBarIntent.Unpin -> ChatIntent.Selection.SetPinned(false)
                    ChatActionBarIntent.Archive -> ChatIntent.Selection.OpenArchiveConfirm(true)
                    ChatActionBarIntent.Restore -> ChatIntent.Selection.OpenArchiveConfirm(false)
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
                    SearchFieldState(list.query, stringResource(FeatureStrings.string.chats_search_hint),showClose=list.query.isNotBlank()),
                    onIntent = { intent ->
                        when (intent) {
                            is SearchFieldIntent.Change -> {
                                send(ChatIntent.List.SetQuery(intent.query))
                            }
                            SearchFieldIntent.Submit -> send(ChatIntent.List.SetQuery(list.query))
                            SearchFieldIntent.Close -> send(ChatIntent.List.SetQuery(""))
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
                    onIntent = { send(ChatIntent.List.SwitchTab(true)) },
                )
            }
        }

        // Topic filter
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
                                intent.id?.let { send(ChatIntent.Selection.AssignTopic(it)) }
                            } else {
                                send(ChatIntent.List.FilterByTopic(intent.id))
                            }
                        }
                        ChatTopicFilterIntent.Edit ->
                            send(ChatIntent.Topics.OpenCreate)
                        is ChatTopicFilterIntent.Rename -> send(ChatIntent.Topics.OpenEdit(intent.id))
                        is ChatTopicFilterIntent.Remove -> send(ChatIntent.Topics.OpenDelete(intent.id))
                        ChatTopicFilterIntent.Sort -> send(ChatIntent.List.OpenSort)
                    }
                },
            )
        }

        // List
        val display = remember(content, resources) { content.toChatListDisplayState(resources) }
        val archiveCallout = content.toArchiveCalloutState(resources)

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
            contentPadding = PaddingValues(bottom = if (reserveBottomBarSpace) 86.dp else spacing.s0),
        ) {
            if (list.searchLoading) item {
                LoadingSkeleton(
                    LoadingSkeletonState(
                        stringResource(StudyStrings.string.studyhub_common_loading),
                        rows = 1,
                    ),
                )
            }
            if (list.searchError) item {
                PrimaryButton(
                    PrimaryButtonState(stringResource(FeatureStrings.string.chats_retry_search)),
                    { send(ChatIntent.List.SetQuery(list.query)) },
                )
            }
            display.emptyMessage?.let { message -> item { Text(message) } }
            display.channelHeading?.let { heading -> item { Text(heading) } }

            val pinnedCount = display.channels.count { it.pinned }
            /*if (display.pinnedSectionEnabled && pinnedCount in 1 until display.channels.size) {
                item(key = "pinned-heading") {
                    Text(
                        stringResource(FeatureStrings.string.chats_pinned),
                        Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        style = typography.label.emphasized,
                        color = colors.text.primary,
                    )
                }
            }*/

            itemsIndexed(display.channels, key = { _, row -> row.id }) { index, row ->
                if (display.pinnedSectionEnabled && pinnedCount > 0 && index == pinnedCount) {
                    Box(
                        Modifier.fillMaxWidth().padding(bottom = spacing.s200),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Box(Modifier.fillMaxWidth(.44f).height(stroke.small).background(colors.text.secondary))
                    }
                }
                Box {
                    ChannelRow(
                        row,
                        onIntent = { intent ->
                            if (!list.assigningTopic) {
                                when (intent) {
                                    is ChannelRowIntent.ShowActions ->
                                        onContextChannelChange(intent.id)
                                    is ChannelRowIntent.Open ->
                                        send(ChatIntent.Chat.OpenChannel(intent.id))
                                    is ChannelRowIntent.Select ->
                                        send(ChatIntent.Selection.ToggleChannel(intent.id))
                                }
                            }
                        },
                    )
                    // Popup — в composable-дереве, один раз, вне onIntent
                    if (contextChannelId == row.id) {
                        ChannelActionPopup(
                            ChannelActionPopupState(row.id, row.pinned, list.archived, canDetach = list.selectedTopicId != null),
                            onIntent = { intent ->
                                onContextChannelChange(null)
                                send(intent)
                            },
                        )
                    }
                }
            }

            archiveCallout?.let { callout ->
                item(key = "archive-callout") {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            Box(
                                Modifier.fillMaxWidth(.44f).height(stroke.small)
                                    .background(colors.text.secondary),
                            )
                        }
                        ArchiveCallout(callout)
                    }
                }
            }

            if (display.teachers.isNotEmpty()) item {
                Text(stringResource(FeatureStrings.string.chats_teachers))
            }
            items(display.teachers, key = { "teacher-${it.name}" }) { result ->
                ChatSearchResultRow(result, onIntent = { send(ChatIntent.OpenTeacher(result.name)) })
            }
            if (display.messages.isNotEmpty()) item {
                Text(stringResource(FeatureStrings.string.chats_messages))
            }
            items(display.messages, key = { "message-${it.first}" }) { (_, result, intent) ->
                ChatSearchResultRow(result, onIntent = { send(intent) })
            }
        }
    }
}