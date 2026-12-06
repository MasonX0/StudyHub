package ru.sdevo09.chats.presentation.component.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import ru.sdevo09.chats.presentation.component.chat.component.readonlyfooter.ReadOnlyFooter
import ru.sdevo09.chats.R as FeatureStrings
import ru.sdevo09.chats.presentation.component.chat.component.channelheader.ChannelHeader
import ru.sdevo09.chats.presentation.component.chat.component.channelheader.ChannelHeaderIntent
import ru.sdevo09.chats.presentation.component.chat.component.channelheader.ChannelHeaderState
import ru.sdevo09.chats.presentation.component.chat.component.messagebubble.MessageBubble
import ru.sdevo09.chats.presentation.component.chat.component.messagebubble.MessageBubbleIntent
import ru.sdevo09.chats.presentation.component.chat.component.messagebubble.MessageBubbleState
import ru.sdevo09.chats.presentation.component.common.utils.toChannelDate
import ru.sdevo09.chats.presentation.component.common.utils.toChannelDateLabel
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.chats.presentation.model.OpenChatState
import ru.sdevo09.chats.presentation.model.ChatScreenState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState

@Composable
internal fun OpenedChatSection(
    content: ChatScreenState.Content,
    send: (ChatIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val resources = LocalContext.current.resources
    val channel = content.list.channels.firstOrNull { it.id == content.openChannelId } ?: return
    val chat = content.chat

    Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
        val details = (chat as? OpenChatState.Content)?.channelDetails
            ?.takeIf { it.id == channel.id }
        val teacher = details?.teacher ?: channel.teacher
        ChannelHeader(
            ChannelHeaderState(details?.name ?: channel.name, teacher, details?.memberCount),
            onIntent = { intent ->
                when (intent) {
                    ChannelHeaderIntent.OpenChannel -> send(ChatIntent.OpenTeacher(channel.name))
                    ChannelHeaderIntent.Back -> send(ChatIntent.NavigateBack)
                    ChannelHeaderIntent.OpenTeacher -> send(ChatIntent.OpenTeacher(teacher))
                }
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            when (chat) {
                is OpenChatState.Loading -> {
                    if (chat.previous == null) item {
                        LoadingSkeleton(
                            LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading), rows = 2)
                        )
                    }
                }
                is OpenChatState.Error -> item {
                    PrimaryButton(
                        PrimaryButtonState(stringResource(FeatureStrings.string.chats_retry_history)),
                        { send(ChatIntent.Chat.OpenChannel(channel.id)) },
                    )
                }
                is OpenChatState.Content -> {
                    itemsIndexed(chat.messages, key = { _, m -> m.id }) { index, message ->
                        val date = message.sentAt?.toChannelDate()
                        val previousDate = chat.messages.getOrNull(index - 1)?.sentAt?.toChannelDate()
                        if (date != null && date != previousDate) {
                            Text(
                                date.toChannelDateLabel(resources),
                                Modifier.fillMaxWidth().padding(bottom = spacing.s200),
                                textAlign = TextAlign.Center,
                                style = typography.label.regular,
                                color = colors.text.secondary,
                            )
                        }
                        MessageBubble(
                            MessageBubbleState(message, enabled = !chat.isAuthorTyping),
                            onIntent = { event ->
                                when (event) {
                                    is MessageBubbleIntent.OpenAuthor -> send(ChatIntent.OpenTeacher(event.name))
                                    is MessageBubbleIntent.ShowReactions ->
                                        send(ChatIntent.Chat.OpenReactions(event.messageId))
                                }
                            },
                        )
                    }
//                    if (chat.isAuthorTyping) item(key = "author-typing") {
//                        LoadingSkeleton(LoadingSkeletonState(stringResource(FeatureStrings.string.chats_author_typing), rows = 2))
//                    }
                }
                OpenChatState.Idle -> Unit
            }
        }

        ReadOnlyFooter(
            stringResource(FeatureStrings.string.chats_read_only),
            Modifier.padding(horizontal = spacing.s400)
        )
    }
}