package ru.sdevo09.schedule.presentation.component
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun LessonNoteRow(state: LessonNoteRowState, onIntent: (String) -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val typography = AshinaTheme.typography
    val display = state.toDisplay(LocalContext.current.resources, colors)
    val shape = RoundedCornerShape(shapes.medium)
    Row(modifier.fillMaxWidth().clip(shape).background(display.background)
        .border(themeStroke.small, display.accent.copy(alpha = .5f), shape)
        .clickable(role = Role.Button) { onIntent(state.id) }
        .padding(spacing.s300), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.s200)) {
        Column(Modifier.weight(1f)) {
            Text(state.title, style = typography.body.emphasized, color = colors.text.primary)
            Text(state.preview, style = typography.label.regular, color = colors.text.secondary,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(display.label, style = typography.label.emphasized, color = display.accent)
    }
}
