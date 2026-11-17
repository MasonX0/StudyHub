package ru.sdevo09.design_system.core.scheme.alias.scheme

import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyBodyAlias
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyDisplayAlias
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyHeadlineAlias
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyLabelAlias
import ru.sdevo09.design_system.core.scheme.alias.component.typography.TypographyTitleAlias

interface TypographyAlias {
    val display : TypographyDisplayAlias
    val headline: TypographyHeadlineAlias
    val title: TypographyTitleAlias
    val body : TypographyBodyAlias
    val label: TypographyLabelAlias
}