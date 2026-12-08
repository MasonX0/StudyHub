// Компонент ChannelRow.
package ru.sdevo09.chats.presentation.screen.chatlist.components.channelrow

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChannelRowIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChannelRowSelection
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChannelRowState
import ru.sdevo09.chats.presentation.screen.chatlist.utils.toChannelRowDisplayState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.avatar.Avatar
import ru.sdevo09.design_system.component.atom.avatar.AvatarState

@Composable
internal fun ChannelRow(
    state: ChannelRowState,
    onIntent: (ChannelRowIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    val display = state.toChannelRowDisplayState(colors)
    val selectionModifier = display.selected
        ?.let { value -> Modifier.semantics { selected = value } }
        ?: Modifier
    Row(
        modifier.fillMaxWidth().heightIn(min = display.minimumHeight)
            .clip(RoundedCornerShape(shapes.medium))
            .background(display.background)
            .then(selectionModifier)
            .combinedClickable(
                role = Role.Button,
                onClick = { onIntent(display.clickIntent) },
                onLongClick = { onIntent(display.longClickIntent) },
            )
            .padding(horizontal = spacing.s200, vertical = spacing.s100),
        horizontalArrangement = Arrangement.spacedBy(spacing.s300),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(AvatarState(initials = display.initials))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.s100)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.s100),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    display.title,
                    modifier = Modifier.weight(1f),
                    style = typography.body.emphasized,
                    color = colors.text.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    display.time,
                    color = colors.text.secondary,
                    style = typography.label.emphasized,
                    maxLines = 1,
                )
                if (display.showPin) {
                    Image(
                        painterResource(DesignR.drawable.ic_studyhub_pin_compact),
                        contentDescription = stringResource(StudyLocale.string.studyhub_common_pinned),
                        colorFilter = ColorFilter.tint(colors.icon.primary),
                        modifier = Modifier.size(18.dp),
                    )
                }
                display.priorityBackground?.let { background ->
                    Box(
                        Modifier.size(17.dp).background(background, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("!", style = typography.label.emphasized, color = display.priorityForeground)
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.s100),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    display.preview,
                    modifier = Modifier.weight(1f),
                    maxLines = display.previewMaxLines,
                    overflow = TextOverflow.Ellipsis,
                    color = colors.text.secondary,
                    style = typography.label.regular,
                )
                display.unread?.let { unread ->
                    Box(
                        Modifier.size(18.dp).background(colors.other.surfacePressed, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(unread, style = typography.label.emphasized, color = colors.text.primary)
                    }
                }
            }
        }
        display.selected?.let { isSelected ->
            Box(Modifier.width(themeStroke.small).height(52.dp).background(colors.text.secondary))
            Box(
                Modifier.size(20.dp).border(themeStroke.small, display.selectionOutline, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Box(Modifier.size(14.dp).background(colors.other.accentPrimary, CircleShape))
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ChannelRowPreview() {
    AshinaTheme(isDarkTheme = false) {
        val themeSpacing = AshinaTheme.spacing
        val sample = ChannelRowState(
            id = "mason",
            title = "Mason",
            initials = "M",
            preview = stringResource(StudyLocale.string.studyhub_ui_preview_channel_text),
            time = stringResource(StudyLocale.string.studyhub_ui_preview_yesterday),
            priority = 3,
            pinned = true,
            unread = 1,
            selection = ChannelRowSelection.Default,
        )
        Column(
            Modifier.padding(themeSpacing.s500),
            verticalArrangement = Arrangement.spacedBy(themeSpacing.s300),
        ) {
            ChannelRowSelection.entries.forEach { selection ->
                ChannelRow(sample.copy(selection = selection), {})
            }
        }
    }
}
