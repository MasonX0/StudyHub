package ru.sdevo09.design_system.component.organism.navigation.bottombaritem

import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarDestination
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarIntent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

internal data class BottomBarItemDisplayState(
    val destination: BottomBarDestination,
    val selected: Boolean,
    val enabled: Boolean,
    val iconSize: Dp,
    val iconTint: Color,
    val label: Int?,
    val labelColor: Color,
    val weight: Float,
    val navigation: BottomBarIntent.Navigate?,
)
