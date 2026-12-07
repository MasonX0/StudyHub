// Назначение: Компонент интерфейса NoteBlockRow для блокнота.
package ru.sdevo09.notes.presentation.screen.noteviewer.components.noteblockrow
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.res.painterResource
import ru.sdevo09.design_system.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun NoteBlockRow(label: String, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeSpacing = AshinaTheme.spacing
    val themeStroke = AshinaTheme.stroke
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val shape = RoundedCornerShape(shapes.medium)
    Row(modifier.fillMaxWidth().heightIn(min = 50.dp).clip(shape).background(colors.other.accentSubtle)
        .border(themeStroke.small, colors.other.accentTint, shape)
        .clickable(role = Role.Button, onClick = onIntent).padding(themeSpacing.s300),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis,
            style = themeTypography.body.emphasized, color = colors.text.primary)
        Icon(painterResource(R.drawable.ic_studyhub_chevron_menu), null, tint = colors.icon.secondary)
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun NoteBlockRowPreview() {
    AshinaTheme(isDarkTheme = false) {
        NoteBlockRow(stringResource(StudyLocale.string.studyhub_ui_preview_formulas), onIntent = {})
    }
}
