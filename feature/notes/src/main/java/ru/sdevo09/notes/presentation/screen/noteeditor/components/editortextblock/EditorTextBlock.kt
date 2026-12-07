// Назначение: Компонент интерфейса EditorTextBlock для блокнота.
package ru.sdevo09.notes.presentation.screen.noteeditor.components.editortextblock

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R
import ru.sdevo09.notes.presentation.screen.noteeditor.model.EditorTextBlockState

@Composable
internal fun EditorTextBlock(state: EditorTextBlockState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val shapes = AshinaTheme.shape
    val stroke = AshinaTheme.stroke
    val typography = AshinaTheme.typography
    Row(
        modifier.fillMaxWidth()
            .background(colors.other.accentSubtle, RoundedCornerShape(shapes.medium))
            .border(stroke.small, colors.other.borderDefault, RoundedCornerShape(shapes.medium))
            .clickable(role = Role.Button, onClick = onIntent)
            .padding(spacing.s400),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.s200),
    ) {
        Text(state.emoji.orEmpty(), style = typography.body.regular)
        Column(Modifier.weight(1f)) {
            Text(state.title, style = typography.body.emphasized, color = colors.text.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (state.text.isNotBlank()) Text(state.text, style = typography.label.regular, color = colors.text.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(painterResource(R.drawable.ic_studyhub_chevron), null, Modifier.size(spacing.s400), tint = colors.icon.secondary)
    }
}
@Preview(widthDp = 350, showBackground = true)
@Composable
private fun EditorTextBlockPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.s200),
        ) {
            EditorTextBlock(
                EditorTextBlockState(emoji = "📝", title = "Заголовок блока", text = "Короткое описание содержимого"),
                onIntent = {},
            )
            EditorTextBlock(
                EditorTextBlockState(emoji = "📌", title = "Без описания", text = ""),
                onIntent = {},
            )
            EditorTextBlock(
                EditorTextBlockState(
                    emoji = "🔥",
                    title = "Очень длинный заголовок, который должен обрезаться многоточием",
                    text = "И очень длинный текст описания, который тоже обрезается",
                ),
                onIntent = {},
            )
        }
    }
}
