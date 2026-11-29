package ru.sdevo09.design_system.component.molecule.search
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun NoResults(title: String, explanation: String, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeTypography = AshinaTheme.typography
    val colors = AshinaTheme.colorScheme
    val typography = themeTypography.body
    val spacing = AshinaTheme.spacing
    Column(
        modifier.fillMaxWidth()
            .background(colors.other.accentSubtle, RoundedCornerShape(shapes.medium))
            .padding(spacing.s400),
        verticalArrangement = Arrangement.spacedBy(spacing.s200),
    ) {
        Text(title, style = typography.emphasized, color = colors.other.accentPrimary)
        Text(explanation, style = typography.regular, color = colors.text.secondary)
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun NoResultsPreview() {
    AshinaTheme(isDarkTheme = false) {
        NoResults(stringResource(StudyLocale.string.studyhub_common_no_results), stringResource(StudyLocale.string.studyhub_ui_preview_empty_search))
    }
}
