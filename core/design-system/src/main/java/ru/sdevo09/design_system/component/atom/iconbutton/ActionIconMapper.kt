package ru.sdevo09.design_system.component.atom.iconbutton

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.component.state.InteractionState
import ru.sdevo09.design_system.core.scheme.alias.component.other.ShapeAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class ActionIconDisplayState(
    val icon: Int,
    val description: String,
    val enabled: Boolean,
    val size: Dp,
    val shape: Shape,
    val background: Color,
    val border: Color?,
    val tint: Color,
)

internal fun ActionIconState.toActionIconDisplayState(hovered: Boolean, pressed: Boolean, themeColors: ColorSchemeAlias, themeShape: ShapeAlias): ActionIconDisplayState {
    val state = this
    val colors = themeColors
    val other = colors.other
    val enabled = state.interaction != InteractionState.Disabled
    val visual = when {
        !enabled -> InteractionState.Disabled
        pressed -> InteractionState.Pressed
        hovered -> InteractionState.Hover
        else -> state.interaction
    }
    val style = state.style
    val color = when (style) {
        ActionIconStyle.Surface -> when (visual) {
            InteractionState.Hover -> other.accentSubtle
            InteractionState.Pressed -> other.surfacePressed
            InteractionState.Disabled -> other.noteLowBackground
            else -> colors.background.secondary
        }
        ActionIconStyle.Accent -> when (visual) {
            InteractionState.Hover -> other.accentSubtle
            InteractionState.Pressed -> other.accentPrimary
            else -> other.accentTint
        }
        ActionIconStyle.Subtle -> when (visual) {
            InteractionState.Hover -> other.accentSubtle
            InteractionState.Pressed -> other.accentTint
            else -> colors.background.primary
        }
        ActionIconStyle.Success -> when (visual) {
            InteractionState.Hover -> other.successBackground
            InteractionState.Pressed -> other.successForeground
            else -> other.successTint
        }
        ActionIconStyle.Warning -> if (visual == InteractionState.Pressed) other.noteMedium else other.noteMediumBackground
    }
    val border = when (style) {
        ActionIconStyle.Surface -> null
        ActionIconStyle.Accent -> other.accentPressed
        ActionIconStyle.Subtle -> other.accentTint
        ActionIconStyle.Success, ActionIconStyle.Warning -> other.strongOutline
    }
    val shape = if (style == ActionIconStyle.Accent && !state.squared) CircleShape else RoundedCornerShape(themeShape.medium)
    return ActionIconDisplayState(state.icon, state.description, enabled,
        if (style == ActionIconStyle.Subtle) 34.dp else 44.dp, shape, color, border,
        if (enabled || style != ActionIconStyle.Surface) colors.icon.primary else other.disabledForeground)
}
