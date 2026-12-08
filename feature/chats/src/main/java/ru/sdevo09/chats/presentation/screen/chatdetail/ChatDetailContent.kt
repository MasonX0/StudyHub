// Назначение: Компонент интерфейса ChatDetailContent для чатов.
package ru.sdevo09.chats.presentation.screen.chatdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import ru.sdevo09.chats.R as FeatureStrings
import ru.sdevo09.chats.presentation.screen.chatdetail.components.messagebubble.MessageBubble
import ru.sdevo09.chats.presentation.screen.chatdetail.components.readonlyfooter.ReadOnlyFooter
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailIntent
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChatDetailState
import ru.sdevo09.chats.presentation.screen.chatdetail.model.MessageBubbleIntent
import ru.sdevo09.chats.presentation.screen.chatdetail.model.MessageBubbleState
import ru.sdevo09.chats.presentation.shared.utils.toChannelDate
import ru.sdevo09.chats.presentation.shared.utils.toChannelDateLabel
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyStrings
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeleton
import ru.sdevo09.design_system.component.molecule.loading.LoadingSkeletonState

@Composable
internal fun ChatDetailContent(
    chat: ChatDetailState,
    send: (ChatDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val resources = LocalContext.current.resources
    Column(modifier.fillMaxSize().padding(horizontal = spacing.s500, vertical = spacing.s300), verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            when (chat) {
                is ChatDetailState.Loading -> {
                    if (chat.previous == null) item {
                        LoadingSkeleton(
                            LoadingSkeletonState(stringResource(StudyStrings.string.studyhub_common_loading), rows = 2)
                        )
                    }
                }
                is ChatDetailState.Error -> item {
                    PrimaryButton(
                        PrimaryButtonState(stringResource(FeatureStrings.string.chats_retry_history)),
                        { send(ChatDetailIntent.RetryLoad) },
                    )
                }
                is ChatDetailState.Content -> {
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
                                    is MessageBubbleIntent.OpenAuthor -> send(ChatDetailIntent.OpenTeacher(event.name))
                                    is MessageBubbleIntent.ShowReactions ->
                                        send(ChatDetailIntent.OpenReactions(event.messageId))
                                }
                            },
                        )
                    }
                }
            }
        }

        ReadOnlyFooter(
            stringResource(FeatureStrings.string.chats_read_only),
            Modifier.padding(horizontal = spacing.s400)
        )
    }
}
