package ru.sdevo09.design_system.core.scheme.impl.scheme

import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyBodyAlias
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyDisplayAlias
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyHeadlineAlias
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyTitleAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.TypographyAlias
import ru.sdevo09.design_system.core.scheme.impl.component.typography.DefaultTypographyBody
import ru.sdevo09.design_system.core.scheme.impl.component.typography.DefaultTypographyDisplay
import ru.sdevo09.design_system.core.scheme.impl.component.typography.DefaultTypographyHeadline
import ru.sdevo09.design_system.core.scheme.impl.component.typography.DefaultTypographyLabel
import ru.sdevo09.design_system.core.scheme.impl.component.typography.DefaultTypographyTitle

object DefaultTypography: TypographyAlias {
    override val display = DefaultTypographyDisplay
    override val headline = DefaultTypographyHeadline
    override val title = DefaultTypographyTitle
    override val body = DefaultTypographyBody
    override val label = DefaultTypographyLabel
}