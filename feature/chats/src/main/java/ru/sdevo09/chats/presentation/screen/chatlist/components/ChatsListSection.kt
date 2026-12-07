// Назначение: Показывает список каналов и меню выбранного канала.
// Компонент ChatsListSection.
package ru.sdevo09.chats.presentation.screen.chatlist.components

import ru.sdevo09.chats.presentation.screen.chatlist.components.channelactionpopup.ChannelActionPopup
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
import ru.sdevo09.chats.R as FeatureStrings
import ru.sdevo09.chats.presentation.screen.chatlist.components.archivecallout.ArchiveCallout
import ru.sdevo09.chats.presentation.screen.chatlist.components.channelrow.ChannelRow
import ru.sdevo09.chats.presentation.screen.chatlist.components.searchresult.ChatSearchResultRow
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChannelActionPopupState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChannelRowIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.chats.presentation.screen.chatlist.utils.toArchiveCalloutState
import ru.sdevo09.chats.presentation.screen.chatlist.utils.toChatListDisplayState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState

@Composable
internal fun ChatsListSection(
    content: ChatListState.Content,
    send: (ChatListIntent) -> Unit,
    contextChannelId: String?,
    onContextChannelChange: (String?) -> Unit,
    reserveBottomBarSpace: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val stroke = AshinaTheme.stroke
    val resources = LocalContext.current.resources
    val list = content.list

    val display = remember(content, resources) { content.toChatListDisplayState(resources) }
    val archiveCallout = content.toArchiveCalloutState(resources)

    LazyColumn(
        modifier = modifier,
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
                { send(ChatListIntent.List.SetQuery(list.query)) },
            )
        }
        display.emptyMessage?.let { message -> item { Text(message) } }
        display.channelHeading?.let { heading -> item { Text(heading) } }

        val pinnedCount = display.channels.count { it.pinned }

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
                                    send(ChatListIntent.OpenChat(intent.id))
                                is ChannelRowIntent.Select ->
                                    send(ChatListIntent.Selection.ToggleChannel(intent.id))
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
            ChatSearchResultRow(result, onIntent = { send(ChatListIntent.OpenTeacher(result.name)) })
        }
        if (display.messages.isNotEmpty()) item {
            Text(stringResource(FeatureStrings.string.chats_messages))
        }
        items(display.messages, key = { "message-${it.first}" }) { (_, result, intent) ->
            ChatSearchResultRow(result, onIntent = { send(intent) })
        }
    }
}
