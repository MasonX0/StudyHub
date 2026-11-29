package ru.sdevo09.design_system.component.molecule.feedbacktoast
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun FeedbackToast(state: FeedbackToastState, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val shapes = AshinaTheme.shape
    val spacing = AshinaTheme.spacing
    val stroke = AshinaTheme.stroke
    val typography = AshinaTheme.typography
    val shape = RoundedCornerShape(shapes.small)
    Text(
        state.message,
        modifier.background(colors.other.surfacePressed, shape)
            .border(stroke.small, colors.other.dateOutline, shape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = spacing.s400, vertical = spacing.s200),
        color = colors.text.primary,
        style = typography.label.emphasized,
    )
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun FeedbackToastPreview() {
    AshinaTheme(isDarkTheme = false) {
        FeedbackToast(FeedbackToastState(stringResource(StudyLocale.string.studyhub_common_pinned_chat)))
    }
}
