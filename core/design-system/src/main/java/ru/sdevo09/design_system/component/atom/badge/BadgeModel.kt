package ru.sdevo09.design_system.component.atom.badge



data class BadgeState(val label: String, val tone: BadgeTone, val enabled: Boolean = true)

enum class BadgeTone { High, Medium, Low, Success, LegacyPurple, SystemBlue, SystemGray, LegacyDark }
