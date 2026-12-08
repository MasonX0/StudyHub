package ru.sdevo09.design_system.component.atom.pill
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column
import ru.sdevo09.design_system.component.state.InteractionState

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import ru.sdevo09.design_system.AshinaTheme

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun Pill(state: PillState, onIntent: (PillIntent) -> Unit, modifier: Modifier = Modifier, onLongClick: (() -> Unit)? = null) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val themeStroke = AshinaTheme.stroke
    val themeTypography = AshinaTheme.typography
    val shapes = AshinaTheme.shape
    val shape = if (state.squared) RoundedCornerShape(shapes.small) else CircleShape
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val hovered by source.collectIsHoveredAsState()
    val display = state.toPillDisplayState(pressed, hovered, colors, themeSpacing, themeTypography)
    Box(
        modifier.clip(shape).background(display.background)
            .then(display.stroke?.let { Modifier.border(themeStroke.small, it, shape) } ?: Modifier)
            .semantics { selected = display.selected }
            .combinedClickable(
                onLongClick = onLongClick,
                enabled = display.enabled,
                interactionSource = source,
                indication = null,
                role = Role.Tab,
                onClick = { onIntent(PillIntent.Click) },
            )
            .padding(horizontal = display.horizontalPadding, vertical = display.verticalPadding),
    ) {
        Text(
            display.label,
            style = display.typography,
            color = display.foreground,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun PillPreview() {
    AshinaTheme(isDarkTheme = false) {
        Column {
            InteractionState.entries.forEach { interaction ->
                Pill(PillState(stringResource(StudyLocale.string.studyhub_ui_preview_physics), interaction = interaction), onIntent = {})
            }
        }
    }
}
