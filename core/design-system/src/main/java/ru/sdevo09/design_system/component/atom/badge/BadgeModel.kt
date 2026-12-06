package ru.sdevo09.design_system.component.atom.badge

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color



data class BadgeState(val label: String, val tone: BadgeTone, val enabled: Boolean = true)

enum class BadgeTone { High, Medium, Low, Success, LegacyPurple, SystemBlue, SystemGray, LegacyDark }

internal data class BadgeDisplayState(
    val label: String,
    val background: Color,
    val foreground: Color,
)
