package ru.sdevo09.design_system.component.atom.datecell
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun DateLabel(label: String, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeTypography = AshinaTheme.typography
    Text(label, modifier = modifier, color = colors.text.secondary,
        style = themeTypography.label.regular)
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun DateLabelPreview() {
    AshinaTheme(isDarkTheme = false) {
        DateLabel(stringResource(StudyLocale.string.studyhub_ui_preview_date))
    }
}
