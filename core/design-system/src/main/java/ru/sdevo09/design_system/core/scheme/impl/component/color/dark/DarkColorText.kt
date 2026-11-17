package ru.sdevo09.design_system.core.scheme.impl.component.color.dark

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorTextAlias
import ru.sdevo09.design_system.core.tokens.DesignSystemColorTokens

object DarkColorText : ColorTextAlias {
    override val primary: Color = DesignSystemColorTokens.Dark.textPrimary
    override val secondary: Color = DesignSystemColorTokens.Dark.textSecondary
    override val tertiary: Color = DesignSystemColorTokens.Dark.textTertiary
}