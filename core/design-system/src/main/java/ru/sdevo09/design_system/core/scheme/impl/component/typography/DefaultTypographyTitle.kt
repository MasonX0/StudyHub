package ru.sdevo09.design_system.core.scheme.impl.component.typography

import androidx.compose.ui.text.TextStyle
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyTitleAlias
import ru.sdevo09.design_system.core.tokens.TypographyTokens

object DefaultTypographyTitle : TypographyTitleAlias {
    override val regular: TextStyle = TextStyle(
        fontWeight = TypographyTokens.Weight.regular,
        fontSize = TypographyTokens.Size.title,
        lineHeight = TypographyTokens.LineHeight.title,
        letterSpacing = TypographyTokens.Tracking.none
    )

    override val emphasized: TextStyle = TextStyle(
        fontWeight = TypographyTokens.Weight.emphasized,
        fontSize = TypographyTokens.Size.title,
        lineHeight = TypographyTokens.LineHeight.title,
        letterSpacing = TypographyTokens.Tracking.none
    )
}