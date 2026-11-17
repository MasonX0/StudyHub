package ru.sdevo09.design_system.core.scheme.impl.component.typography

import androidx.compose.ui.text.TextStyle
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyDisplayAlias
import ru.sdevo09.design_system.core.tokens.TypographyTokens

object DefaultTypographyDisplay : TypographyDisplayAlias {
    override val regular: TextStyle = TextStyle(
        fontWeight = TypographyTokens.Weight.regular,
        fontSize = TypographyTokens.Size.display,
        lineHeight = TypographyTokens.LineHeight.display,
        letterSpacing = TypographyTokens.Tracking.none
    )

    override val emphasized: TextStyle = TextStyle(
        fontWeight = TypographyTokens.Weight.emphasized,
        fontSize = TypographyTokens.Size.display,
        lineHeight = TypographyTokens.LineHeight.display,
        letterSpacing = TypographyTokens.Tracking.none
    )
}