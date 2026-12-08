// Компонент ChatSearchResultRow.
package ru.sdevo09.chats.presentation.screen.chatlist.components.searchresult

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.util.Locale
import ru.sdevo09.chats.presentation.screen.chatlist.model.ChatSearchResultState
import ru.sdevo09.chats.presentation.screen.chatlist.utils.toDisplay
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.R as StudyLocale

@Composable
internal fun ChatSearchResultRow(state: ChatSearchResultState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val display = state.toDisplay(LocalConfiguration.current.locales[0] ?: Locale.getDefault())
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(if (display.isMessage) shapes.high else shapes.medium)
    val outline = if (display.isMessage) Modifier else Modifier.border(themeStroke.small, colors.other.accentTint, shape)
    Column(
        modifier.fillMaxWidth().heightIn(min = if (display.isMessage) 140.dp else 62.dp)
            .clip(shape).background(colors.other.accentSubtle).then(outline)
            .clickable(role = Role.Button, onClick = onIntent)
            .padding(horizontal = if (display.isMessage) spacing.s400 else spacing.s300,
                vertical = if (display.isMessage) spacing.s400 else spacing.s200),
        verticalArrangement = Arrangement.spacedBy(if (display.isMessage) spacing.s300 else spacing.s0),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
            Text(display.title, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = if (display.isMessage) colors.other.accentPrimary else colors.text.primary,
                style = if (display.isMessage) typography.body.emphasized else typography.title.emphasized)
            Icon(painterResource(R.drawable.ic_studyhub_search_result_forward), null, Modifier.size(24.dp),
                tint = colors.icon.secondary)
        }
        display.secondary?.let { Text(it, color = colors.text.secondary, style = typography.label.emphasized) }
        display.snippet?.let { value ->
            val snippet = buildAnnotatedString {
                append(value)
                display.highlight?.let { addStyle(SpanStyle(color = colors.other.accentPrimary), it.first, it.last + 1) }
            }
            Text(snippet, style = typography.body.regular, color = colors.text.primary, maxLines = 2,
                overflow = TextOverflow.Ellipsis)
        }
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun ChatSearchResultRowPreview() {
    AshinaTheme(isDarkTheme = false) {
        val themeSpacing = AshinaTheme.spacing
        Column(Modifier.padding(themeSpacing.s500), verticalArrangement = Arrangement.spacedBy(themeSpacing.s300)) {
            ChatSearchResultRow(ChatSearchResultState.Message(
                stringResource(StudyLocale.string.studyhub_ui_preview_math_practice), stringResource(StudyLocale.string.studyhub_ui_preview_teacher), Instant.parse("2026-11-16T12:05:00Z").toEpochMilli(),
                stringResource(StudyLocale.string.studyhub_ui_preview_practice_long), "1–4",
            ), {})
            ChatSearchResultRow(ChatSearchResultState.Teacher(stringResource(StudyLocale.string.studyhub_ui_preview_math_teacher), stringResource(StudyLocale.string.studyhub_ui_preview_math)), {})
        }
    }
}
