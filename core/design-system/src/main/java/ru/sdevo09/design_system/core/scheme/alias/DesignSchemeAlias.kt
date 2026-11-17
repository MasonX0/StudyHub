package ru.sdevo09.design_system.core.scheme.alias

import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.design_system.core.scheme.alias.component.other.ShapeAlias
import ru.sdevo09.design_system.core.scheme.alias.component.other.SpacingAlias
import ru.sdevo09.design_system.core.scheme.alias.component.other.StrokeAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.TypographyAlias

interface DesignSchemeAlias {
    val color : ColorSchemeAlias
    val shape : ShapeAlias
    val spacing : SpacingAlias
    val typography : TypographyAlias

    val stroke : StrokeAlias
}