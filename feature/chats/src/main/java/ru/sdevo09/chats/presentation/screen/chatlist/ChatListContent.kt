// Компонент ChatListContent.
package ru.sdevo09.chats.presentation.screen.chatlist

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ru.sdevo09.chats.R as FeatureStrings
import ru.sdevo09.chats.presentation.screen.chatlist.components.ChatsListSection
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState

@Composable
internal fun ChatListContent(
    state: ChatListState,
    context: ChatListState.Content?,
    send: (ChatListIntent) -> Unit,
    contextChannelId: String? = null,
    onContextChannelChange: (String?) -> Unit = {},
    reserveBottomBarSpace: Boolean = true,
) {
    val spacing = AshinaTheme.spacing

    BackHandler(enabled = shouldHandleBack(context)) {
        send(ChatListIntent.NavigateBack)
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(
                start = spacing.s500,
                end = spacing.s500,
                bottom = spacing.s300,
                top = if (state is ChatListState.Content) spacing.s200 else spacing.s300,
            ),
        verticalArrangement = Arrangement.spacedBy(spacing.s200),
    ) {
        when (state) {
            is ChatListState.Loading -> LoadingSkeleton(
                LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading))
            )
            is ChatListState.Error -> {
                Text(stringResource(FeatureStrings.string.chats_load_failed))
                PrimaryButton(
                    PrimaryButtonState(stringResource(StudyStrings.string.studyhub_common_retry)),
                    { send(ChatListIntent.RetryLoad) },
                )
            }
            is ChatListState.Content -> ChatsListSection(
                content = state,
                send = send,
                contextChannelId = contextChannelId,
                onContextChannelChange = onContextChannelChange,
                reserveBottomBarSpace = reserveBottomBarSpace,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun shouldHandleBack(content: ChatListState.Content?): Boolean {
    if (content == null) return false
    return content.list.assigningTopic ||
            content.list.selectedChannelIds.isNotEmpty() ||
            content.list.query.isNotBlank() ||
            content.list.archived ||
            content.list.selectedTopicId != null
}
