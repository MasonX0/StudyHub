package ru.sdevo09.design_system.core.scheme.impl.component.color.light

import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorTextAlias
import ru.sdevo09.design_system.core.tokens.DesignSystemColorTokens

object LightColorText : ColorTextAlias {
    override val primary: Color = DesignSystemColorTokens.Light.textPrimary
    override val secondary: Color = DesignSystemColorTokens.Light.textSecondary
    override val tertiary: Color = DesignSystemColorTokens.Light.textTertiary
}