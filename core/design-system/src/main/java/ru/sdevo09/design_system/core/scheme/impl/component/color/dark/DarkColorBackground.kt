package ru.sdevo09.design_system.core.scheme.impl.component.color.dark

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorBackgroundAlias
import ru.sdevo09.design_system.core.tokens.DesignSystemColorTokens

object DarkColorBackground: ColorBackgroundAlias {
    override val primary: Color = DesignSystemColorTokens.Dark.backgroundPrimary
    override val secondary: Color = DesignSystemColorTokens.Dark.backgroundSecondary
    override val tertiary: Color = DesignSystemColorTokens.Dark.backgroundTertiary
}