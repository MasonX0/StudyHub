// Назначение: Компонент интерфейса DayHeading для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.components.fields.dayheading
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun DayHeading(date: String, count: String, modifier: Modifier = Modifier) {
    val themeSpacing = AshinaTheme.spacing
    val themeTypography = AshinaTheme.typography
    val theme = AshinaTheme.colorScheme
    Row(
        modifier.fillMaxWidth().padding(horizontal = themeSpacing.s400),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(themeSpacing.s200),
    ) {
        Text(date, Modifier.weight(1f), style = themeTypography.body.emphasized, color = theme.text.primary)
        Text(count, style = themeTypography.label.emphasized, color = theme.text.secondary)
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun DayHeadingPreview() {
    AshinaTheme(isDarkTheme = false) {
        DayHeading(stringResource(StudyLocale.string.studyhub_ui_preview_date), stringResource(StudyLocale.string.studyhub_ui_preview_lesson_count))
    }
}
