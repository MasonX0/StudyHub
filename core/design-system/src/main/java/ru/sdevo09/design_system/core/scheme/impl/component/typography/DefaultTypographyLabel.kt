package ru.sdevo09.design_system.core.scheme.impl.component.typography

import androidx.compose.ui.text.TextStyle
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyLabelAlias
import ru.sdevo09.design_system.core.tokens.TypographyTokens

object DefaultTypographyLabel : TypographyLabelAlias {
    override val regular: TextStyle = TextStyle(
        fontWeight = TypographyTokens.Weight.regular,
        fontSize = TypographyTokens.Size.label,
        lineHeight = TypographyTokens.LineHeight.label,
        letterSpacing = TypographyTokens.Tracking.none
    )

    override val emphasized: TextStyle = TextStyle(
        fontWeight = TypographyTokens.Weight.emphasized,
        fontSize = TypographyTokens.Size.label,
        lineHeight = TypographyTokens.LineHeight.label,
        letterSpacing = TypographyTokens.Tracking.none
    )
}