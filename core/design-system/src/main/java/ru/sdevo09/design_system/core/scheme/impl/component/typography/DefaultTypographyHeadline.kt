package ru.sdevo09.design_system.core.scheme.impl.component.typography

import androidx.compose.ui.text.TextStyle
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyHeadlineAlias
import ru.sdevo09.design_system.core.tokens.TypographyTokens

object DefaultTypographyHeadline : TypographyHeadlineAlias {
    override val regular: TextStyle = TextStyle(
        fontWeight = TypographyTokens.Weight.regular,
        fontSize = TypographyTokens.Size.headline,
        lineHeight = TypographyTokens.LineHeight.headline,
        letterSpacing = TypographyTokens.Tracking.none
    )

    override val emphasized: TextStyle = TextStyle(
        fontWeight = TypographyTokens.Weight.emphasized,
        fontSize = TypographyTokens.Size.headline,
        lineHeight = TypographyTokens.LineHeight.headline,
        letterSpacing = TypographyTokens.Tracking.none
    )
}