package ru.sdevo09.design_system.core.scheme.impl.component.color.light

import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorOtherAlias
import ru.sdevo09.design_system.core.tokens.DesignSystemColorTokens

object LightColorOther : ColorOtherAlias {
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

    override val accentTint = DesignSystemColorTokens.Component.actionSoftBlue
    override val accentPressed = DesignSystemColorTokens.Component.actionPressed
    override val disabledForeground = DesignSystemColorTokens.NeutralRamp.step400
    override val dateOutline = DesignSystemColorTokens.NeutralRamp.step800

    override val accentPrimary = DesignSystemColorTokens.Light.accentPrimary
    override val accentSubtle = DesignSystemColorTokens.Light.accentSubtle
    override val accentOnAccent = DesignSystemColorTokens.Light.accentOnAccent

    override val borderDefault = DesignSystemColorTokens.Light.borderDefault
    override val borderFocus = DesignSystemColorTokens.Light.borderFocus

    override val noteHigh = DesignSystemColorTokens.Light.noteHigh
    override val noteHighBackground = DesignSystemColorTokens.Light.noteHighBackground
    override val noteMedium = DesignSystemColorTokens.Light.noteMedium
    override val noteMediumBackground = DesignSystemColorTokens.Light.noteMediumBackground
    override val noteLow = DesignSystemColorTokens.Light.noteLow
    override val noteLowBackground = DesignSystemColorTokens.Light.noteLowBackground

    override val successForeground = DesignSystemColorTokens.Light.successForeground
    override val successBackground = DesignSystemColorTokens.Light.successBackground

    override val brandNavy = DesignSystemColorTokens.Light.brandNavy
    override val brandPeach = DesignSystemColorTokens.Light.brandPeach
}