package ru.sdevo09.learning.presentation.component

import androidx.compose.ui.res.stringResource

import ru.sdevo09.learning.R

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun LearningAction(state: LearningActionState, onIntent: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val themeTypography = AshinaTheme.typography
    val shapes = AshinaTheme.shape
    val display = state.toDisplay(colors)
    Box(
        modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(shapes.small))
            .background(display.background)
            .clickable(enabled = state.enabled, role = Role.Button, onClick = onIntent)
            .padding(horizontal = themeSpacing.s400),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(themeSpacing.s200)) {
            state.icon?.let { Icon(painterResource(it), null, Modifier.size(themeSpacing.s500), tint = display.foreground) }
            Text(state.title, style = themeTypography.body.emphasized, color = display.foreground)
        }
    }
}

@Preview(widthDp = 350, showBackground = true)
@Composable
private fun LearningActionPreview() {
    AshinaTheme {
        val spacing = AshinaTheme.spacing
        Column(verticalArrangement = Arrangement.spacedBy(spacing.s200)) {
            LearningAction(LearningActionState(stringResource(R.string.learning_notes), quick = true), {})
            LearningAction(LearningActionState(stringResource(R.string.learning_submit), enabled = false, quick = true), {})
            LearningAction(LearningActionState(stringResource(R.string.learning_tests), enabled = false), {})
        }
    }
}
