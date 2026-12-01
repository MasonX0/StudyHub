package ru.sdevo09.chats.presentation.component

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ru.sdevo09.chats.R as FeatureStrings
import ru.sdevo09.chats.presentation.component.chat.OpenedChatSection
import ru.sdevo09.chats.presentation.component.chatslist.ChatsListSection
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState

@Composable
internal fun ChatsContent(
    state: ChatScreenState,
    context: ChatScreenState.Content?,
    send: (ChatIntent) -> Unit,
    contextChannelId: String? = null,
    onContextChannelChange: (String?) -> Unit = {},
    reserveBottomBarSpace: Boolean = true,
) {
    val spacing = AshinaTheme.spacing

    BackHandler(enabled = shouldHandleBack(context)) {
        send(ChatIntent.NavigateBack)
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(
                    start = spacing.s500,
                    end = spacing.s500,
                    bottom = spacing.s300,
                    top = if (context?.list?.archived == true || context?.openChannelId != null) {
                        spacing.s0
                    } else {
                        spacing.s300
                    },
                ),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            when (state) {
                is ChatScreenState.Loading -> LoadingSkeleton(
                    LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading))
                )
                is ChatScreenState.Error -> {
                    Text(stringResource(FeatureStrings.string.chats_load_failed))
                    PrimaryButton(
                        PrimaryButtonState(stringResource(StudyStrings.string.studyhub_common_retry)),
                        { send(ChatIntent.RetryLoad) },
                    )
                }
                is ChatScreenState.Content -> {
                    if (state.openChannelId == null) {
                        ChatsListSection(
                            content = state,
                            send = send,
                            contextChannelId = contextChannelId,
                            onContextChannelChange = onContextChannelChange,
                            reserveBottomBarSpace = reserveBottomBarSpace,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        OpenedChatSection(
                            content = state,
                            send = send,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        if (contextChannelId != null) {
            Box(Modifier.matchParentSize().background(AshinaTheme.colorScheme.other.brandNavy.copy(alpha = .22f)))
        }
    }
}

private fun shouldHandleBack(content: ChatScreenState.Content?): Boolean {
    if (content == null) return false
    return content.list.assigningTopic ||
            content.openChannelId != null ||
            content.list.selectedChannelIds.isNotEmpty() ||
            content.list.query.isNotBlank() ||
            content.list.archived ||
            content.list.selectedTopicId != null
}