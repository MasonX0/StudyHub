package ru.sdevo09.design_system.component.atom.pill

import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.design_system.core.scheme.alias.component.other.SpacingAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.TypographyAlias

internal data class PillDisplayState(
    val label: String,
    val enabled: Boolean,
    val selected: Boolean,
    val background: Color,
    val foreground: Color,
    val stroke: Color?,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val typography: TextStyle,
)

internal fun PillState.toPillDisplayState(pressed: Boolean, hovered: Boolean, themeColors: ColorSchemeAlias, themeSpacing: SpacingAlias, themeTypography: TypographyAlias): PillDisplayState {
    val state = this
    val colors = themeColors
    val spacing = themeSpacing
    val enabled = state.interaction != InteractionState.Disabled
    val visual = when {
        !enabled -> InteractionState.Disabled
        pressed -> InteractionState.Pressed
        hovered && state.interaction == InteractionState.Default -> InteractionState.Hover
        else -> state.interaction
    }
    val (background, foreground, stroke) = when (visual) {
        InteractionState.Default -> Triple(colors.background.secondary, colors.text.secondary, if (squared) colors.other.strongOutline else colors.other.borderDefault)
        InteractionState.Hover -> Triple(colors.other.accentSubtle, colors.other.accentPrimary, colors.other.accentTint)
        InteractionState.Pressed -> Triple(colors.other.accentPressed, colors.other.accentOnAccent, null)
        InteractionState.Selected -> Triple(if (squared) colors.other.brandNavy else colors.other.accentPrimary, colors.other.accentOnAccent, null)
        InteractionState.Disabled -> Triple(colors.other.noteLowBackground, colors.other.disabledForeground, null)
    }
    val small = state.size == PillSize.Small
    return PillDisplayState(state.label, enabled, state.interaction == InteractionState.Selected,
        background, foreground, stroke, if (small) spacing.s400 else spacing.s500,
        if (small) spacing.s200 else 10.dp,
        if (small) themeTypography.label.emphasized else themeTypography.body.emphasized)
}
