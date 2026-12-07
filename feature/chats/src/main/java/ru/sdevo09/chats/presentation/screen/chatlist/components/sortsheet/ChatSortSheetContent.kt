// Назначение: Компонент интерфейса ChatSortSheetContent для чатов.
package ru.sdevo09.chats.presentation.screen.chatlist.components.sortsheet

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatListIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSort
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSortSheetState
import ru.sdevo09.chats.presentation.screen.chatlist.utils.toDisplay
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.molecule.sheetheader.SheetCloseHeader

@Composable
internal fun ChatSortSheetContent(
    state: ChatSortSheetState,
    onIntent: (ChatListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shapes = AshinaTheme.shape
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val display = state.toDisplay(LocalContext.current.resources, colors)
    val spacing = AshinaTheme.spacing
    val style = themeTypography.body.emphasized
    val shape = RoundedCornerShape(shapes.small)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        SheetCloseHeader(stringResource(StudyLocale.string.studyhub_common_sort), onIntent = { onIntent(ChatListIntent.Overlay.Dismiss) })
        Row(
            Modifier.fillMaxWidth().height(42.dp).clip(shape)
                .background(display.timeBackground)
                .clickable(role = Role.Button) { onIntent(display.timeAction) }
                .padding(horizontal = spacing.s400),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(StudyLocale.string.studyhub_common_sort_time), color = colors.text.primary, style = style)
            Icon(painterResource(R.drawable.ic_studyhub_chevron_option), null,
                Modifier.padding(start = spacing.s300), tint = colors.icon.primary)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text(display.timeLabel, color = colors.other.accentPrimary, style = style)
            }
        }
        Box(
            Modifier.fillMaxWidth().height(42.dp).clip(shape)
                .background(display.priorityBackground)
                .clickable(role = Role.Button) { onIntent(display.priorityAction) },
            contentAlignment = Alignment.Center,
        ) {
            Text(stringResource(StudyLocale.string.studyhub_common_sort_priority), color = colors.text.primary, style = style)
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun ChatSortSheetPreview() {
    AshinaTheme {
        val themeSpacing = AshinaTheme.spacing
        Column(verticalArrangement = Arrangement.spacedBy(themeSpacing.s400)) {
            ChatSort.entries.forEach { sort -> ChatSortSheetContent(ChatSortSheetState(sort), onIntent = {}) }
        }
    }
}
