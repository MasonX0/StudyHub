// Назначение: Компонент интерфейса WeekBadge для расписания.
package ru.sdevo09.schedule.presentation.shared.components.fields.weekbadge
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun WeekBadge(label: String, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.small)
    Text(
        text = label,
        modifier = modifier.heightIn(min = 26.dp).background(colors.other.noteLowBackground, shape)
            .border(themeStroke.small, colors.other.accentPrimary, shape)
            .padding(horizontal = spacing.s200, vertical = spacing.s100),
        color = colors.text.primary,
        style = themeTypography.label.emphasized,
    )
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun WeekBadgePreview() {
    AshinaTheme(isDarkTheme = false) {
        WeekBadge(stringResource(StudyLocale.string.studyhub_ui_preview_week))
    }
}
