// Компонент MessageBubble.
package ru.sdevo09.chats.presentation.screen.chatdetail.components.messagebubble

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.Instant
import ru.sdevo09.chats.R
import ru.sdevo09.chats.domain.model.Message
import ru.sdevo09.chats.domain.model.MessageRole
import ru.sdevo09.chats.presentation.screen.chatdetail.model.MessageBubbleIntent
import ru.sdevo09.chats.presentation.screen.chatdetail.model.MessageBubbleState
import ru.sdevo09.chats.presentation.screen.chatdetail.utils.toDisplayState
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as StudyLocale

@Composable
internal fun MessageBubble(
    state: MessageBubbleState,
    onIntent: (MessageBubbleIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val typography = themeTypography.label
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.high)
    val display = state.toDisplayState(LocalContext.current.resources, colors)
    val open = { onIntent(MessageBubbleIntent.ShowReactions(state.message.id)) }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom) {
        val placeholder = painterResource(if (state.message.role == MessageRole.Teacher) R.drawable.chat_teacher else R.drawable.chat_lead)
        coil.compose.AsyncImage(model = state.message.avatarUrl, placeholder = placeholder, error = placeholder, fallback = placeholder,
            contentDescription = display.author, contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape).clickable { onIntent(MessageBubbleIntent.OpenAuthor(display.author)) })
        Column(
            Modifier.widthIn(max = 280.dp).clip(shape).background(display.background)
                .then(display.accent?.let { Modifier.border(themeStroke.small, it, shape) } ?: Modifier)
                .combinedClickable(enabled = state.enabled, onLongClick = open, onClick = {})
                .padding(horizontal = spacing.s300, vertical = spacing.s200),
            verticalArrangement = Arrangement.spacedBy(spacing.s100),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s200), verticalAlignment = Alignment.CenterVertically) {
                Text(display.author, style = typography.emphasized, color = colors.text.primary)
                Text(display.authorRole, modifier = Modifier
                    .padding(horizontal = spacing.s200, vertical = spacing.s100),
                    style = typography.regular, color = colors.other.accentPrimary)
            }
            Text(display.body, style = typography.regular, color = colors.text.primary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
                display.reaction?.let { Text(it, style = typography.regular, color = colors.text.primary) }
                Spacer(Modifier.weight(1f))
                display.time?.let { Text(it, style = typography.regular, color = colors.text.secondary) }
                display.accent?.let { accent ->
                    Box(Modifier.size(16.dp).border(themeStroke.small, accent, RoundedCornerShape(shapes.full)), contentAlignment = Alignment.Center) {
                        Text("!", style = typography.emphasized, color = accent)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun MessageBubblePreview() {
    AshinaTheme(isDarkTheme = false) {
        val themeSpacing = AshinaTheme.spacing
        val teacher = Message("1", stringResource(StudyLocale.string.studyhub_ui_preview_teacher), stringResource(StudyLocale.string.studyhub_ui_preview_practice_short),
            reaction = "👍", sentAt = Instant.parse("2026-11-16T12:05:00Z").toEpochMilli())
        Column(Modifier.padding(themeSpacing.s500), verticalArrangement = Arrangement.spacedBy(themeSpacing.s300)) {
            MessageBubble(MessageBubbleState(teacher, enabled = true), {})
            MessageBubble(MessageBubbleState(
                teacher.copy(author = stringResource(StudyLocale.string.studyhub_ui_preview_lead), role = MessageRole.GroupLead, reaction = null), enabled = true,
            ), {})
            (1..3).forEach { priority ->
                MessageBubble(MessageBubbleState(teacher.copy(priority = priority, reaction = null), enabled = true), {})
            }
        }
    }
}
