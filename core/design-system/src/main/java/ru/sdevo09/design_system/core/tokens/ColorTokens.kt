package ru.sdevo09.design_system.core.tokens

import androidx.compose.ui.graphics.Color

object DesignSystemColorTokens {
    object NeutralRamp {
        val step0 = Color(0xFFFFFFFF)
        val step25 = Color(0xFFF5F7FB)
        val step50 = Color(0xFFEAF0F6)
        val step75 = Color(0xFFEAF0F9)
        val step100 = Color(0xFFEDF0F5)
        val step150 = Color(0xFFDEE5EF)
        val step200 = Color(0xFFBAC7D8)
        val step300 = Color(0xFFADBBD0)
        val step400 = Color(0xFF71849D)
        val step500 = Color(0xFF5C6D85)
        val step600 = Color(0xFF58677E)
        val step700 = Color(0xFF34465D)
        val step750 = Color(0xFF2C3748)
        val step800 = Color(0xFF253449)
        val step850 = Color(0xFF1B2738)
        val step900 = Color(0xFF15253F)
        val step950 = Color(0xFF101824)
        val step1000 = Color(0xFF000000)
    }

    object Quarantine {
        val purple = Color(0xFF6155F5)
        val systemBlue = Color(0xFF0088FF)
        val systemLabel = Color(0xFF3C3C43)
        val darkBackground = Color(0xFF1B1B1B)
    }

    object Component {
        val scrim = NeutralRamp.step1000
        val scheduleLab = Color(0xFFFFAA00)
        val actionSoftBlue = Color(0xFFA7C4FF)
        val actionPressed = Color(0xFF243F6C)
        val brandPeachSoft = Color(0xFFF6C6A9)
        val labGlow = Color(0xFFFF8D28)
        val successGlow = Color(0xFF34C759)
        val loadingGlow = NeutralRamp.step1000
        val surfacePressed = NeutralRamp.step200
        val successTint = Color(0xFF8CD9B1)
        val strongOutline = NeutralRamp.step950
        val legacyPurple = Quarantine.purple
        val systemBlue = Quarantine.systemBlue
        val systemGray = Quarantine.systemLabel
        val legacyDark = Quarantine.darkBackground
        val legacyOnBadge = NeutralRamp.step0
    }

    object Light {
        val backgroundPrimary = NeutralRamp.step25
        val backgroundSecondary = NeutralRamp.step0
        val backgroundTertiary = NeutralRamp.step50

        val textPrimary = NeutralRamp.step900
        val textSecondary = NeutralRamp.step600
        val textTertiary = NeutralRamp.step500

        val iconPrimary = NeutralRamp.step900
        val iconSecondary = NeutralRamp.step600
        val iconTertiary = NeutralRamp.step500

        val accentPrimary = Color(0xFF265BD8)
        val accentSubtle = Color(0xFFEDF3FF)
        val accentOnAccent = NeutralRamp.step0

        val borderDefault = NeutralRamp.step150
        val borderFocus = accentPrimary

        val noteHigh = Color(0xFFC4334B)
        val noteHighBackground = Color(0xFFFFF0F2)
        val noteMedium = Color(0xFF906000)
        val noteMediumBackground = Color(0xFFFFF4D6)
        val noteLow = NeutralRamp.step500
        val noteLowBackground = NeutralRamp.step100

        val successForeground = Color(0xFF24704E)
        val successBackground = Color(0xFFE9F6EE)

        val brandNavy = Color(0xFF152F60)
        val brandPeach = Component.brandPeachSoft
    }

    object Dark {
        val backgroundPrimary = NeutralRamp.step950
        val backgroundSecondary = NeutralRamp.step850
        val backgroundTertiary = NeutralRamp.step800

        val textPrimary = NeutralRamp.step75
        val textSecondary = NeutralRamp.step200
        val textTertiary = Color(0xFF9AAFC9)

        val iconPrimary = NeutralRamp.step75
        val iconSecondary = NeutralRamp.step200
        val iconTertiary = NeutralRamp.step400

        val accentPrimary = Component.actionSoftBlue
        val accentSubtle = Component.actionPressed
        val accentOnAccent = Color(0xFF12264A)

        val borderDefault = NeutralRamp.step700
        val borderFocus = accentPrimary

        val noteHigh = Color(0xFFFF9CAD)
        val noteHighBackground = Color(0xFF482837)
        val noteMedium = Color(0xFFFFD385)
        val noteMediumBackground = Color(0xFF433A29)
        val noteLow = NeutralRamp.step300
        val noteLowBackground = NeutralRamp.step750

        val successForeground = Color(0xFF8CD9B1)
        val successBackground = Color(0xFF1F3A31)

        val brandNavy = Color(0xFF152F60)
        val brandPeach = Component.brandPeachSoft
    }
}