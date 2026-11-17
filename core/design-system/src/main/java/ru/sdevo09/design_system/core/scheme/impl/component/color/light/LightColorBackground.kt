package ru.sdevo09.design_system.core.scheme.impl.component.color.light

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorBackgroundAlias
import ru.sdevo09.design_system.core.tokens.DesignSystemColorTokens

object LightColorBackground: ColorBackgroundAlias {
    override val primary: Color = DesignSystemColorTokens.Light.backgroundPrimary
    override val secondary: Color = DesignSystemColorTokens.Light.backgroundSecondary
    override val tertiary: Color = DesignSystemColorTokens.Light.backgroundTertiary
}