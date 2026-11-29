package ru.sdevo09.design_system.core.scheme.impl.component.color.dark

import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorOtherAlias
import ru.sdevo09.design_system.core.tokens.DesignSystemColorTokens

object DarkColorOther : ColorOtherAlias {
    override val scrim = DesignSystemColorTokens.Component.scrim
    override val scheduleLab = DesignSystemColorTokens.Component.scheduleLab
    override val labGlow = DesignSystemColorTokens.Component.labGlow
    override val successGlow = DesignSystemColorTokens.Component.successGlow
    override val loadingGlow = DesignSystemColorTokens.Component.loadingGlow
    override val surfacePressed = DesignSystemColorTokens.Component.surfacePressed
    override val successTint = DesignSystemColorTokens.Component.successTint
    override val strongOutline = DesignSystemColorTokens.Component.strongOutline
    override val legacyPurple = DesignSystemColorTokens.Component.legacyPurple
    override val systemBlue = DesignSystemColorTokens.Component.systemBlue
    override val systemGray = DesignSystemColorTokens.Component.systemGray
    override val legacyDark = DesignSystemColorTokens.Component.legacyDark
    override val legacyOnBadge = DesignSystemColorTokens.Component.legacyOnBadge

    override val accentTint = DesignSystemColorTokens.Dark.accentPrimary
    override val accentPressed = DesignSystemColorTokens.Dark.textSecondary
    override val disabledForeground = DesignSystemColorTokens.Dark.iconTertiary
    override val dateOutline = DesignSystemColorTokens.Dark.borderDefault

    override val accentPrimary = DesignSystemColorTokens.Dark.accentPrimary
    override val accentSubtle = DesignSystemColorTokens.Dark.accentSubtle
    override val accentOnAccent = DesignSystemColorTokens.Dark.accentOnAccent

    override val borderDefault = DesignSystemColorTokens.Dark.borderDefault
    override val borderFocus = DesignSystemColorTokens.Dark.borderFocus

    override val noteHigh = DesignSystemColorTokens.Dark.noteHigh
    override val noteHighBackground = DesignSystemColorTokens.Dark.noteHighBackground
    override val noteMedium = DesignSystemColorTokens.Dark.noteMedium
    override val noteMediumBackground = DesignSystemColorTokens.Dark.noteMediumBackground
    override val noteLow = DesignSystemColorTokens.Dark.noteLow
    override val noteLowBackground = DesignSystemColorTokens.Dark.noteLowBackground

    override val successForeground = DesignSystemColorTokens.Dark.successForeground
    override val successBackground = DesignSystemColorTokens.Dark.successBackground

    override val brandNavy = DesignSystemColorTokens.Dark.brandNavy
    override val brandPeach = DesignSystemColorTokens.Dark.brandPeach
}