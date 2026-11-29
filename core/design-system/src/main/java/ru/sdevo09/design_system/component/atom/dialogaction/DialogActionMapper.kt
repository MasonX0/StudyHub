package ru.sdevo09.design_system.component.atom.dialogaction

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class DialogActionDisplayState(
    val label: String, val enabled: Boolean, val background: Color, val foreground: Color,
)

internal fun DialogActionState.toDialogActionDisplayState(themeColors: ColorSchemeAlias): DialogActionDisplayState {
    val colors = themeColors.other
    val background = when {
        !enabled -> colors.noteLowBackground
        tone == DialogActionTone.Destructive -> colors.noteHigh
        else -> colors.noteLow
    }
    val foreground = if (enabled) colors.legacyOnBadge else colors.disabledForeground
    return DialogActionDisplayState(label, enabled, background, foreground)
}
