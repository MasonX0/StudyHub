package ru.sdevo09.chats.presentation.component
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.presentation.component.channelheader.ChannelHeader
import ru.sdevo09.chats.presentation.component.channelheader.ChannelHeaderState
import ru.sdevo09.chats.presentation.component.channelheader.ChannelHeaderIntent
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import androidx.compose.ui.platform.LocalContext
import ru.sdevo09.chats.R as FeatureStrings
import ru.sdevo09.design_system.R as StudyStrings
import androidx.compose.ui.res.stringResource

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import ru.sdevo09.chats.presentation.component.actionbar.ChatActionBar
import ru.sdevo09.chats.presentation.component.actionbar.ChatActionBarIntent
import ru.sdevo09.chats.presentation.component.actionbar.toChatActionBarState
import ru.sdevo09.chats.presentation.component.archivecallout.ArchiveCallout
import ru.sdevo09.chats.presentation.component.archivecallout.toArchiveCalloutState
import ru.sdevo09.chats.presentation.component.channelrow.ChannelRow
import ru.sdevo09.chats.presentation.component.channelrow.ChannelRowIntent
import ru.sdevo09.chats.presentation.component.messagebubble.MessageBubble
import ru.sdevo09.chats.presentation.component.messagebubble.MessageBubbleIntent
import ru.sdevo09.chats.presentation.component.messagebubble.MessageBubbleState
import ru.sdevo09.chats.presentation.component.searchresult.ChatSearchResultRow
import ru.sdevo09.chats.presentation.component.topicfilter.ChatTopicFilterBar
import ru.sdevo09.chats.presentation.component.topicfilter.ChatTopicFilterIntent
import ru.sdevo09.chats.presentation.component.topicfilter.ChatTopicFilterMode
import ru.sdevo09.chats.presentation.component.topicfilter.ChatTopicFilterState
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatOverlay
import ru.sdevo09.chats.presentation.model.ChatState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.molecule.search.SearchField
import ru.sdevo09.design_system.component.molecule.search.SearchFieldIntent
import ru.sdevo09.design_system.component.molecule.search.SearchFieldState

@Composable
internal fun ChatsContent(
    state: ChatState,
    send: (ChatIntent) -> Unit,
    contextChannelId: String? = null,
    reserveBottomBarSpace: Boolean = true,
) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val stroke = AshinaTheme.stroke
    val resources = LocalContext.current.resources
    val content = state as? ChatState.Content
    BackHandler(enabled = content != null &&
        (content.archived || content.selected.isNotEmpty() || content.query.isNotBlank() || content.open != null)
    ) { send(ChatIntent.Back) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().padding(
                start = spacing.s500, end = spacing.s500, bottom = spacing.s300,
                top = if (content?.archived == true || content?.open != null) spacing.s0 else spacing.s300,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            when (state) {
                is ChatState.Loading -> LoadingSkeleton(LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading)))
                is ChatState.Error -> {
                    Text(stringResource(FeatureStrings.string.chats_load_failed))
                    PrimaryButton(PrimaryButtonState(stringResource(StudyStrings.string.studyhub_common_retry)), { send(ChatIntent.Retry) })
                }
                is ChatState.Content -> {
                    val channel = state.channels.firstOrNull { it.id == state.open }
                    if (channel != null) {
                        val details = state.channelDetails?.takeIf { it.id == channel.id }
                        val teacher = details?.teacher ?: channel.teacher
                        ChannelHeader(ChannelHeaderState(details?.name ?: channel.name, teacher, details?.memberCount),
                            onIntent = { intent ->
                                when (intent) {
                                    ChannelHeaderIntent.OpenChannel -> send(ChatIntent.OpenTeacher(channel.name))
                                    ChannelHeaderIntent.Back -> send(ChatIntent.Back)
                                    ChannelHeaderIntent.OpenTeacher -> send(ChatIntent.OpenTeacher(teacher))
                                }
                            })
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
                            if (state.historyLoading && state.messages.isEmpty()) item {
                                LoadingSkeleton(LoadingSkeletonState(
                                    stringResource(StudyStrings.string.studyhub_common_loading), rows = 2,
                                ))
                            }
                            if (state.historyError) item {
                                PrimaryButton(PrimaryButtonState(stringResource(FeatureStrings.string.chats_retry_history)), { send(ChatIntent.Open(channel.id)) })
                            }
                            itemsIndexed(state.messages, key = { _, message -> message.id }) { index, message ->
                                val date = message.sentAt?.toChannelDate()
                                val previousDate = state.messages.getOrNull(index - 1)?.sentAt?.toChannelDate()
                                if (date != null && date != previousDate) {
                                    Text(date.toChannelDateLabel(resources), Modifier.fillMaxWidth().padding(bottom = spacing.s200),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        style = typography.label.regular, color = colors.text.secondary)
                                }
                                MessageBubble(MessageBubbleState(message, enabled = !state.historyLoading), onIntent = { event ->
                                    when (event) {
                                        is MessageBubbleIntent.OpenAuthor -> send(ChatIntent.OpenTeacher(event.name))
                                        is MessageBubbleIntent.ShowReactions ->
                                            send(ChatIntent.ShowOverlay(ChatOverlay.Reactions(event.messageId)))
                                    }
                                })
                            }
                            if (state.isAuthorTyping) item(key = "author-typing") {
                                LoadingSkeleton(LoadingSkeletonState(stringResource(FeatureStrings.string.chats_author_typing), rows = 2))
                            }
                        }
                        ReadOnlyFooter(stringResource(FeatureStrings.string.chats_read_only), Modifier.padding(horizontal = spacing.s400))
                    } else {
                        state.toChatActionBarState()?.let { bar ->
                            ChatActionBar(bar, onIntent = { intent ->
                                send(when (intent) {
                                    ChatActionBarIntent.Back -> ChatIntent.Back
                                    ChatActionBarIntent.Sort -> ChatIntent.ShowOverlay(ChatOverlay.Sort)
                                    ChatActionBarIntent.AssignTopic -> ChatIntent.ChooseTopic
                                    ChatActionBarIntent.Pin -> ChatIntent.Pin(true)
                                    ChatActionBarIntent.Unpin -> ChatIntent.Pin(false)
                                    ChatActionBarIntent.Archive -> ChatIntent.ShowOverlay(ChatOverlay.ConfirmArchive(true))
                                    ChatActionBarIntent.Restore -> ChatIntent.ShowOverlay(ChatOverlay.ConfirmArchive(false))
                                })
                            })
                        }
                        if (!state.archived && state.selected.isEmpty()) {
                            Row(Modifier.heightIn(min = 52.dp), horizontalArrangement = Arrangement.spacedBy(spacing.s200),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                SearchField(SearchFieldState(state.query, stringResource(FeatureStrings.string.chats_search_hint)), onIntent = { intent ->
                                    when (intent) {
                                        is SearchFieldIntent.Change -> send(ChatIntent.Search(intent.query))
                                        SearchFieldIntent.Submit -> send(ChatIntent.Search(state.query))
                                        SearchFieldIntent.Close -> send(ChatIntent.Search(""))
                                    }
                                }, modifier = Modifier.weight(1f))
                                ActionIcon(ActionIconState(R.drawable.ic_studyhub_archive_action, stringResource(FeatureStrings.string.chats_archive), glyphSize = 18.dp),
                                    onIntent = { send(ChatIntent.ArchiveTab(true)) })
                            }
                        }
                        if (!state.archived) {
                            val mode = if (state.assigningTopic) ChatTopicFilterMode.Assignment else if (state.selected.isEmpty()) ChatTopicFilterMode.Browse else ChatTopicFilterMode.Selection
                            ChatTopicFilterBar(ChatTopicFilterState(state.topics, state.topic, mode, state.selectedChannels.map { it.topic }.distinct().singleOrNull()?.let { setOf(it) }.orEmpty()), onIntent = { intent ->
                                when (intent) {
                                    is ChatTopicFilterIntent.Select -> if (state.assigningTopic) intent.id?.let { send(ChatIntent.Assign(it)) } else send(ChatIntent.Topic(intent.id))
                                    ChatTopicFilterIntent.Edit -> send(ChatIntent.ShowOverlay(ChatOverlay.EditTopic))
                                    ChatTopicFilterIntent.Sort -> send(ChatIntent.ShowOverlay(ChatOverlay.Sort))
                                }
                            })
                        }
                        val listResources = LocalContext.current.resources
                        val display = androidx.compose.runtime.remember(state, listResources) { state.toChatListDisplayState(listResources) }
                        val archiveCallout = state.toArchiveCalloutState(LocalContext.current.resources)
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(spacing.s200),
                            contentPadding = PaddingValues(bottom = if (reserveBottomBarSpace) 86.dp else spacing.s0),
                        ) {
                            if (state.searchLoading) item { LoadingSkeleton(LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading), rows = 1)) }
                            if (state.searchError) item {
                                PrimaryButton(PrimaryButtonState(stringResource(FeatureStrings.string.chats_retry_search)), { send(ChatIntent.Search(state.query)) })
                            }
                            display.emptyMessage?.let { item { Text(it) } }
                            display.channelHeading?.let { item { Text(it) } }
                            val pinnedCount = display.channels.count { it.pinned }
                            if (display.pinnedSectionEnabled && pinnedCount in 1 until display.channels.size) {
                                item(key = "pinned-heading") {
                                    Text(stringResource(FeatureStrings.string.chats_pinned),
                                        Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                        style = typography.label.emphasized, color = colors.text.primary)
                                }
                            }
                            itemsIndexed(display.channels, key = { _, row -> row.id }) { index, row ->
                                if (display.pinnedSectionEnabled && pinnedCount > 0 && index == pinnedCount) {
                                    Box(Modifier.fillMaxWidth().padding(bottom = spacing.s200), contentAlignment = androidx.compose.ui.Alignment.CenterStart) {
                                        Box(Modifier.fillMaxWidth(.44f).height(stroke.small).background(colors.text.secondary))
                                    }
                                }
                                Box {
                                    ChannelRow(row, onIntent = { intent ->
                                        if (!state.assigningTopic) when (intent) {
                                            is ChannelRowIntent.Open -> send(ChatIntent.Open(intent.id))
                                            is ChannelRowIntent.ShowActions ->
                                                send(ChatIntent.ShowOverlay(ChatOverlay.ChannelActions(intent.id)))
                                            is ChannelRowIntent.Select -> send(ChatIntent.Select(intent.id))
                                        }
                                    })
                                    if (contextChannelId == row.id) {
                                        ChannelActionPopup(
                                            ChannelActionPopupState(row.id, row.pinned, state.archived),
                                            onIntent = send,
                                        )
                                    }
                                }
                            }
                            archiveCallout?.let { callout ->
                                item(key = "archive-callout") {
                                    Column(verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
                                        Box(Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.CenterEnd) {
                                            Box(Modifier.fillMaxWidth(.44f).height(stroke.small).background(colors.text.secondary))
                                        }
                                        ArchiveCallout(callout)
                                    }
                                }
                            }
                            if (display.teachers.isNotEmpty()) item { Text(stringResource(FeatureStrings.string.chats_teachers)) }
                            items(display.teachers, key = { "teacher-${it.name}" }) { result ->
                                ChatSearchResultRow(result, onIntent = { send(ChatIntent.OpenTeacher(result.name)) })
                            }
                            if (display.messages.isNotEmpty()) item { Text(stringResource(FeatureStrings.string.chats_messages)) }
                            items(display.messages, key = { "message-${it.first}" }) { (_, result, intent) ->
                                ChatSearchResultRow(result, onIntent = { send(intent) })
                            }
                        }
                    }
                }
            }
        }
        if (contextChannelId != null) {
            Box(Modifier.matchParentSize().background(colors.other.brandNavy.copy(alpha = .22f)))
        }
    }
}
