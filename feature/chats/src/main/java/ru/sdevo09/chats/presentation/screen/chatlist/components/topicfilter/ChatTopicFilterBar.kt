// Компонент ChatTopicFilterBar.
package ru.sdevo09.chats.presentation.screen.chatlist.components.topicfilter

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.domain.model.ChatTopic
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterIntent
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterMode
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatTopicFilterState
import ru.sdevo09.chats.presentation.screen.chatlist.utils.toDisplay
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.pill.Pill

@Composable
internal fun ChatTopicFilterBar(
    state: ChatTopicFilterState,
    onIntent: (ChatTopicFilterIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val menuTopic = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    menuTopic.value?.let { id ->
        ru.sdevo09.design_system.component.organism.sheet.AshinaSheet(
            ru.sdevo09.design_system.component.organism.sheet.AshinaSheetState(true),
            onIntent = { menuTopic.value = null }
        ) {
            listOf(StudyLocale.string.studyhub_common_edit to ChatTopicFilterIntent.Rename(id),
                StudyLocale.string.studyhub_common_remove to ChatTopicFilterIntent.Remove(id)).forEach { (label, action) ->
                androidx.compose.material3.TextButton(onClick = {
                    menuTopic.value = null
                    onIntent(action)
                }, modifier = Modifier.fillMaxWidth()) { androidx.compose.material3.Text(stringResource(label)) }
            }
        }
    }
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val display = state.toDisplay(LocalContext.current.resources)
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val borderColor = when (state.mode) {
        ChatTopicFilterMode.Assignment -> colors.other.accentPrimary
        ChatTopicFilterMode.Browse,
        ChatTopicFilterMode.Selection -> colors.other.noteLowBackground
    }
    val borderWidth = themeStroke.small
    val borderShape = RoundedCornerShape(shapes.small)

    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.s200),
    ) {
        LazyRow(
            Modifier
                .border(borderWidth, borderColor, borderShape)
                .clip(borderShape)
                .weight(1f)
                .height(36.dp),
            contentPadding = PaddingValues(horizontal = spacing.s100),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            items(display.choices) { choice ->
                val topicId = choice.intent.id
                Pill(choice.pill, onIntent = { onIntent(choice.intent) },
                    onLongClick = if (topicId != null && state.mode == ChatTopicFilterMode.Browse) {
                        { menuTopic.value = topicId }
                    } else null)
            }
        }
        ActionIcon(display.create, onIntent = { onIntent(ChatTopicFilterIntent.Edit) })

        Box(
            Modifier
                .width(borderWidth)
                .height(34.dp)
                .background(colors.other.noteLowBackground),
        )

        ActionIcon(display.sort, onIntent = { onIntent(ChatTopicFilterIntent.Sort) }, modifier = Modifier.size(34.dp))
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ChatTopicFilterBarPreview() {
    AshinaTheme(isDarkTheme = false) {
        val themeSpacing = AshinaTheme.spacing
        val topics = listOf(
            ChatTopic("new", stringResource(StudyLocale.string.studyhub_ui_preview_new)),
            ChatTopic("subjects", stringResource(StudyLocale.string.studyhub_ui_preview_subjects)),
        )
        Column(Modifier.padding(themeSpacing.s500), verticalArrangement = Arrangement.spacedBy(themeSpacing.s300)) {
            ChatTopicFilterMode.entries.forEach { mode ->
                ChatTopicFilterBar(ChatTopicFilterState(topics, "new", mode), onIntent = {})
            }
        }
    }
}
