// Компонент ChannelHeader.
package ru.sdevo09.chats.presentation.screen.chatdetail.components.channelheader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.R
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChannelHeaderIntent
import ru.sdevo09.chats.presentation.screen.chatdetail.model.ChannelHeaderState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle

@Composable
internal fun ChannelHeader(state: ChannelHeaderState, onIntent: (ChannelHeaderIntent) -> Unit, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    Row(
        modifier.fillMaxWidth().height(68.dp),
        horizontalArrangement = Arrangement.spacedBy(spacing.s300),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ActionIcon(ActionIconState(DesignR.drawable.ic_studyhub_back, stringResource(DesignR.string.studyhub_common_back)),
            onIntent = { onIntent(ChannelHeaderIntent.Back) })
        Column(Modifier.weight(1f).clickable { onIntent(ChannelHeaderIntent.OpenChannel) }, verticalArrangement = Arrangement.spacedBy(spacing.s100)) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s200), verticalAlignment = Alignment.CenterVertically) {
                Text(state.title, modifier = Modifier.weight(1f, fill = false), style = typography.title.emphasized,
                    color = colors.text.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(painterResource(DesignR.drawable.ic_studyhub_chevron_menu), null,
                    modifier = Modifier.size(spacing.s400), tint = colors.icon.secondary)
            }
            state.memberCount?.let { count ->
                Text(pluralStringResource(R.plurals.chats_members, count, count),
                    style = typography.label.regular, color = colors.text.secondary)
            }
        }
        ActionIcon(ActionIconState(DesignR.drawable.ic_studyhub_person, state.teacher, ActionIconStyle.Accent),
            onIntent = { onIntent(ChannelHeaderIntent.OpenTeacher) })
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun ChannelHeaderPreview() {
    AshinaTheme {
        ChannelHeader(ChannelHeaderState(stringResource(DesignR.string.studyhub_ui_preview_math),
            stringResource(DesignR.string.studyhub_ui_preview_teacher), 28), onIntent = {})
    }
}
