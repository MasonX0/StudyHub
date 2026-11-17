package ru.sdevo09.design_system.core.scheme.impl.component.color.dark

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorIconAlias
import ru.sdevo09.design_system.core.tokens.DesignSystemColorTokens

object DarkColorIcon : ColorIconAlias {
    override val primary: Color = DesignSystemColorTokens.Dark.iconPrimary
    override val secondary: Color = DesignSystemColorTokens.Dark.iconSecondary
    override val tertiary: Color = DesignSystemColorTokens.Dark.iconTertiary
}