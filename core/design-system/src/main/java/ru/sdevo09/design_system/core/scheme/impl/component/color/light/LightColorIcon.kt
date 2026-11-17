package ru.sdevo09.design_system.core.scheme.impl.component.color.light

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorIconAlias
import ru.sdevo09.design_system.core.tokens.DesignSystemColorTokens

object LightColorIcon: ColorIconAlias {
    override val primary: Color = DesignSystemColorTokens.Light.iconPrimary
    override val secondary: Color = DesignSystemColorTokens.Light.iconSecondary
    override val tertiary: Color = DesignSystemColorTokens.Light.iconTertiary
}