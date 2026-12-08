// Назначение: Показывает действия над выбранным каналом.
package ru.sdevo09.chats.presentation.screen.chatlist.components.channelactionpopup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import ru.sdevo09.chats.R
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChannelActionPopupState
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.R as DesignR

// 1. Сначала выносим контент в отдельную функцию (в основной код)
@Composable
internal fun ChannelActionPopupContent(state: ChannelActionPopupState, onIntent: (ChatListIntent) -> Unit) {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing

    Row(Modifier.background(colors.background.secondary, CircleShape).padding(spacing.s100),
        horizontalArrangement = Arrangement.spacedBy(spacing.s100)) {

        ActionIcon(ActionIconState(DesignR.drawable.ic_studyhub_selection_empty,
            stringResource(R.string.chats_channel_select), ActionIconStyle.Subtle, glyphSize = 18.dp),
            onIntent = { onIntent(ChatListIntent.Channel.SelectSingle(state.id)) })

        // 1. Кнопка "Открепить от темы" (только если canDetach == true)
        if (state.canDetach) {
            ActionIcon(ActionIconState(DesignR.drawable.ic_studyhub_chat_deassign_topic,
                stringResource(R.string.remove_from_topic), ActionIconStyle.Subtle, glyphSize = 18.dp),
                onIntent = { onIntent(ChatListIntent.Channel.RemoveFromTopic(state.id)) })
        }

        // 2. Кнопка "Прикрепить к теме" (только если НЕ архив)
        // Если нужно скрывать её, когда уже прикреплен - добавь условие !state.canDetach
        // Но судя по логике, её можно оставить всегда, чтобы можно было добавить в другую тему
        if (!state.archived) {
            ActionIcon(ActionIconState(DesignR.drawable.ic_studyhub_chat_assign_topic,
                stringResource(DesignR.string.studyhub_common_add_to_topic), ActionIconStyle.Subtle, glyphSize = 18.dp),
                onIntent = { onIntent(ChatListIntent.Channel.StartTopicAssignmentFor(state.id)) })
        }

        // ... остальные кнопки (pin, archive)
        ActionIcon(ActionIconState(
            if (state.pinned) DesignR.drawable.ic_studyhub_unpin else DesignR.drawable.ic_studyhub_pin,
            stringResource(if (state.pinned) DesignR.string.studyhub_common_unpin else DesignR.string.studyhub_common_pin),
            ActionIconStyle.Subtle, glyphSize = 18.dp,
        ), onIntent = { onIntent(ChatListIntent.Channel.SetPinned(state.id, !state.pinned)) })

        ActionIcon(ActionIconState(
            if (state.archived) DesignR.drawable.ic_studyhub_restore_archive else DesignR.drawable.ic_studyhub_archive_action,
            stringResource(if (state.archived) DesignR.string.studyhub_common_restore_archive else DesignR.string.studyhub_common_move_archive),
            ActionIconStyle.Subtle, glyphSize = 18.dp,
        ), onIntent = { onIntent(ChatListIntent.Channel.ConfirmArchive(state.id, !state.archived)) })
    }
}

// 2. Теперь оригинальный Popup использует этот контент
@Composable
internal fun ChannelActionPopup(state: ChannelActionPopupState, onIntent: (ChatListIntent) -> Unit) {
    val offset = with(LocalDensity.current) { 42.dp.roundToPx() }
    Popup(
        alignment = Alignment.BottomCenter,
        offset = IntOffset(0, offset),
        onDismissRequest = { onIntent(ChatListIntent.Overlay.Dismiss) },
        properties = PopupProperties(focusable = true),
    ) {
        ChannelActionPopupContent(state, onIntent)
    }
}

// 3. А в превью просто вызываем контент
@Preview(showBackground = true, widthDp = 350, heightDp = 200)
@Composable
private fun ChannelActionPopupPreview() {
    AshinaTheme {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            ChannelActionPopupContent(
                state = ChannelActionPopupState(
                    id = "preview",
                    pinned = false,
                    archived = false,
                    canDetach = true,
                ),
                onIntent = {},
            )
        }
    }
}
