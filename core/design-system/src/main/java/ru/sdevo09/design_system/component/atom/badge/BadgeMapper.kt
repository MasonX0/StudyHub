package ru.sdevo09.design_system.component.atom.badge

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class BadgeDisplayState(
    val label: String,
    val background: Color,
    val foreground: Color,
)

internal fun BadgeState.toBadgeDisplayState(themeColors: ColorSchemeAlias): BadgeDisplayState {
    val colors = themeColors.other
    val (background, foreground) = if (!this.enabled) colors.noteLowBackground to colors.disabledForeground else when (this.tone) {
        BadgeTone.High -> colors.noteHighBackground to colors.noteHigh
        BadgeTone.Medium -> colors.noteMediumBackground to colors.noteMedium
        BadgeTone.Low -> colors.noteLowBackground to colors.noteLow
        BadgeTone.Success -> colors.successBackground to colors.successForeground
        BadgeTone.LegacyPurple -> colors.legacyPurple to colors.legacyOnBadge
        BadgeTone.SystemBlue -> colors.systemBlue to colors.legacyOnBadge
        BadgeTone.SystemGray -> colors.systemGray to colors.legacyOnBadge
        BadgeTone.LegacyDark -> colors.legacyDark to colors.legacyOnBadge
    }
    return BadgeDisplayState(this.label, background, foreground)
}
