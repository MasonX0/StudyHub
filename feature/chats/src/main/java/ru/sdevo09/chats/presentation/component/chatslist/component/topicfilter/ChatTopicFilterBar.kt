package ru.sdevo09.chats.presentation.component.chatslist.component.topicfilter

import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.chats.domain.model.ChatTopic
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.pill.Pill

@Composable
internal fun ChatTopicFilterBar(
    state: ChatTopicFilterState,
    onIntent: (ChatTopicFilterIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                .weight(1f)
                .height(36.dp)
                .border(borderWidth, borderColor, borderShape),
            contentPadding = PaddingValues(horizontal = spacing.s100),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            items(display.choices) { choice ->
                Pill(choice.pill, onIntent = { onIntent(choice.intent) })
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