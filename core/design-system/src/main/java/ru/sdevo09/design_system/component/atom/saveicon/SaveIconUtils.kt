package ru.sdevo09.design_system.component.atom.saveicon

import androidx.compose.foundation.background
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal fun SaveIconState.toSaveIconDisplayState(themeColors: ColorSchemeAlias): SaveIconDisplayState {
    val colors = themeColors
    return SaveIconDisplayState(
        icon = status.icon,
        description = status.description,
        enabled = this.enabled && status in setOf(SaveIconStatus.Ready, SaveIconStatus.Error),
        tint = when (status) {
            SaveIconStatus.Saved -> colors.other.successForeground
            SaveIconStatus.Error -> colors.other.noteHigh
            else -> if (this.enabled) colors.icon.primary else colors.other.disabledForeground
        },
        background = colors.other.accentTint,
    )
}
