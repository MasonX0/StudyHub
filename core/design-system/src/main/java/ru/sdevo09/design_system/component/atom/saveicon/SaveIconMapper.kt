package ru.sdevo09.design_system.component.atom.saveicon

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class SaveIconDisplayState(
    val icon: Int,
    val description: Int,
    val enabled: Boolean,
    val tint: Color,
    val background: Color,
)

internal fun SaveIconState.toSaveIconDisplayState(themeColors: ColorSchemeAlias): SaveIconDisplayState {
    val colors = themeColors
    return SaveIconDisplayState(
        icon = status.icon,
        description = status.description,
        enabled = this.enabled && status in setOf(SaveIconStatus.Ready, SaveIconStatus.Error),
        tint = if (this.enabled) colors.icon.primary else colors.other.disabledForeground,
        background = colors.other.accentTint,
    )
}
