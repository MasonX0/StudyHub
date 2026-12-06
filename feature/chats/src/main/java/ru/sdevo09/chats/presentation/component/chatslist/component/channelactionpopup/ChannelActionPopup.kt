package ru.sdevo09.chats.presentation.component.chatslist.component.channelactionpopup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import ru.sdevo09.chats.R
import ru.sdevo09.chats.presentation.model.ChatIntent
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle
import ru.sdevo09.design_system.R as DesignR

@Composable
internal fun ChannelActionPopup(state: ChannelActionPopupState, onIntent: (ChatIntent) -> Unit) {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val offset = with(LocalDensity.current) { 42.dp.roundToPx() }
    Popup(
        alignment = Alignment.BottomCenter,
        offset = IntOffset(0, offset),
        onDismissRequest = { onIntent(ChatIntent.Overlay.Dismiss) },
        properties = PopupProperties(focusable = true),
    ) {
        Row(Modifier.background(colors.background.secondary, CircleShape).padding(spacing.s100),
            horizontalArrangement = Arrangement.spacedBy(spacing.s100)) {
            ActionIcon(ActionIconState(DesignR.drawable.ic_studyhub_selection_empty,
                stringResource(R.string.chats_channel_select), ActionIconStyle.Subtle, glyphSize = 18.dp),
                onIntent = { onIntent(ChatIntent.Channel.SelectSingle(state.id)) })
            if (state.canDetach) {
                ActionIcon(ActionIconState(DesignR.drawable.ic_studyhub_unpin,
                    stringResource(R.string.remove_from_topic), ActionIconStyle.Subtle, glyphSize = 18.dp),
                    onIntent = { onIntent(ChatIntent.Channel.RemoveFromTopic(state.id)) })
            }
            if (!state.archived) {
                ActionIcon(ActionIconState(DesignR.drawable.ic_studyhub_chat_assign_topic,
                    stringResource(DesignR.string.studyhub_common_add_to_topic), ActionIconStyle.Subtle, glyphSize = 18.dp),
                    onIntent = { onIntent(ChatIntent.Channel.StartTopicAssignmentFor(state.id)) })
            }

            ActionIcon(ActionIconState(
                if (state.pinned) DesignR.drawable.ic_studyhub_unpin else DesignR.drawable.ic_studyhub_pin,
                stringResource(if (state.pinned) DesignR.string.studyhub_common_unpin else DesignR.string.studyhub_common_pin),
                ActionIconStyle.Subtle, glyphSize = 18.dp,
            ), onIntent = { onIntent(ChatIntent.Channel.SetPinned(state.id, !state.pinned)) })
            ActionIcon(ActionIconState(
                if (state.archived) DesignR.drawable.ic_studyhub_restore_archive else DesignR.drawable.ic_studyhub_archive_action,
                stringResource(if (state.archived) DesignR.string.studyhub_common_restore_archive else DesignR.string.studyhub_common_move_archive),
                ActionIconStyle.Subtle, glyphSize = 18.dp,
            ), onIntent = { onIntent(ChatIntent.Channel.ConfirmArchive(state.id, !state.archived)) })
        }
    }
}
