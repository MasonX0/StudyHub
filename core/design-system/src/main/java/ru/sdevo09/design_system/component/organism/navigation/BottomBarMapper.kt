package ru.sdevo09.design_system.component.organism.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class BottomBarDisplayState(
    val width: Dp,
    val height: Dp,
    val background: Color,
    val outline: Color?,
    val glow: Color?,
    val items: List<BottomBarItemDisplayState>,
)

internal fun BottomBarState.toBottomBarDisplayState(themeColors: ColorSchemeAlias): BottomBarDisplayState {
    val colors = themeColors
    val locked = appearance == BottomBarAppearance.ActionsLocked
    val (outline, glow) = when (appearance) {
        BottomBarAppearance.Practice -> colors.other.accentPrimary to colors.other.systemBlue
        BottomBarAppearance.Lab -> colors.other.scheduleLab to colors.other.labGlow
        BottomBarAppearance.Conference -> colors.other.legacyPurple to colors.other.legacyPurple
        BottomBarAppearance.ScheduleLoading -> null to colors.other.loadingGlow
        BottomBarAppearance.Idle, BottomBarAppearance.Standard -> Color.Black to null
        BottomBarAppearance.ActionsLocked -> null to null
        else -> colors.other.successForeground to colors.other.successGlow
    }
    val width = when (appearance) {
        BottomBarAppearance.Practice, BottomBarAppearance.Lecture,
        BottomBarAppearance.Lab, BottomBarAppearance.Conference -> 255.dp
        else -> 253.dp
    }
    return BottomBarDisplayState(
        width = width,
        height = if (appearance == BottomBarAppearance.ScheduleLoading) 68.dp else 70.dp,
        background = if (locked) colors.other.noteLowBackground else colors.background.secondary,
        outline = outline,
        glow = glow,
        items = BottomBarDestination.entries.map { destination ->
            val selected = destination == this.selected
            BottomBarItemDisplayState(
                destination = destination,
                selected = selected,
                enabled = !locked,
                iconSize = if (destination == BottomBarDestination.Schedule) 30.dp else 24.dp,
                iconTint = when {
                    locked -> colors.other.disabledForeground
                    selected && appearance == BottomBarAppearance.ScheduleLoading -> colors.other.loadingGlow
                    selected -> outline?.takeUnless { it == Color.Black } ?: colors.icon.primary
                    else -> colors.icon.secondary
                },
                label = destination.label.takeIf { selected },
                labelColor = if (locked) colors.other.disabledForeground else colors.other.brandNavy,
                weight = if (selected) 1.35f else 1f,
                navigation = BottomBarIntent.Navigate(destination).takeUnless { selected || locked },
            )
        },
    )
}
