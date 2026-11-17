package ru.sdevo09.design_system.core.scheme.impl

import ru.sdevo09.design_system.core.scheme.alias.DesignSchemeAlias
import ru.sdevo09.design_system.core.scheme.impl.component.other.DefaultShape
import ru.sdevo09.design_system.core.scheme.impl.component.other.DefaultSpacing
import ru.sdevo09.design_system.core.scheme.impl.component.other.DefaultStroke
import ru.sdevo09.design_system.core.scheme.impl.scheme.DefaultTypography
import ru.sdevo09.design_system.core.scheme.impl.scheme.color.LightColorScheme

object LightDesignScheme :DesignSchemeAlias{
    override val color = LightColorScheme
    override val shape = DefaultShape
    override val spacing = DefaultSpacing
    override val stroke = DefaultStroke
    override val typography = DefaultTypography
}