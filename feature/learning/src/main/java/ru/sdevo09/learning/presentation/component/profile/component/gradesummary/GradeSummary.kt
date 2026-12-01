package ru.sdevo09.learning.presentation.component.profile.component.gradesummary

import androidx.compose.ui.res.stringResource

import ru.sdevo09.learning.R

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme

import androidx.compose.ui.Alignment

@Composable
internal fun GradeSummary(state: GradeSummaryState, modifier: Modifier = Modifier) {
    val spacing = AshinaTheme.spacing
    val colors = AshinaTheme.colorScheme
    val typography = AshinaTheme.typography
    val shapes = AshinaTheme.shape
    Column(modifier.fillMaxWidth().background(colors.other.noteLow, RoundedCornerShape(shapes.high)).padding(spacing.s500),
        verticalArrangement = Arrangement.spacedBy(spacing.s300)) {
        Text(state.score, modifier = Modifier.align(Alignment.CenterHorizontally),
            style = typography.headline.emphasized, color = colors.other.legacyOnBadge)
        Text(state.details, style = typography.label.regular, color = colors.other.legacyOnBadge)
    }
}

@Preview(widthDp = 350)
@Composable
private fun GradeSummaryPreview() {
    AshinaTheme { GradeSummary(GradeSummaryState(stringResource(R.string.learning_preview_grade), stringResource(R.string.learning_preview_grade_detail))) }
}
