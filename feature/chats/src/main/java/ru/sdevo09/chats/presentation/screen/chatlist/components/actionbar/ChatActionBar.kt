// Компонент ChatActionBar.
package ru.sdevo09.chats.presentation.screen.chatlist.components.actionbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatActionBarIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatActionBarState
import ru.sdevo09.chats.presentation.screen.chatlist.model.PinAction
import ru.sdevo09.chats.presentation.screen.chatlist.utils.toDisplay
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon

@Composable
internal fun ChatActionBar(state: ChatActionBarState, onIntent: (ChatActionBarIntent) -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val display = state.toDisplay(LocalContext.current.resources)
    val typography = AshinaTheme.typography
    Row(
        modifier.fillMaxWidth().height(68.dp),
        horizontalArrangement = Arrangement.spacedBy(themeSpacing.s300),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        display.leading?.let { action ->
            ActionIcon(action.icon, onIntent = { onIntent(action.intent) })
        }
        Text(
            display.title, modifier = Modifier.weight(1f), color = colors.text.primary,
            style = if (display.isCount || display.leading == null) typography.headline.emphasized else typography.title.emphasized,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        display.trailing.forEach { action ->
            ActionIcon(action.icon, onIntent = { onIntent(action.intent) })
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ChatActionBarPreview() {
    AshinaTheme(isDarkTheme = false) {
        val themeSpacing = AshinaTheme.spacing
        Column(Modifier.padding(horizontal = themeSpacing.s500)) {
            ChatActionBar(ChatActionBarState.Archive, {})
            ChatActionBar(ChatActionBarState.Selection(1, archived = false, pin = PinAction.Pin), {})
            ChatActionBar(ChatActionBarState.Selection(2, archived = true, pin = PinAction.Unpin), {})
            ChatActionBar(ChatActionBarState.Selection(3, archived = false, pin = null), {})
            ChatActionBar(ChatActionBarState.TopicAssignment, {})
        }
    }
}
