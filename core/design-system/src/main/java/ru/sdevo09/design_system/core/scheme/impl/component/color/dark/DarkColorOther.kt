package ru.sdevo09.design_system.core.scheme.impl.component.color.dark

import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorOtherAlias
import ru.sdevo09.design_system.core.tokens.DesignSystemColorTokens

object DarkColorOther : ColorOtherAlias {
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