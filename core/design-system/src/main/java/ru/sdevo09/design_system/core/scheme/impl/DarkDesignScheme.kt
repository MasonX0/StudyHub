package ru.sdevo09.design_system.core.scheme.impl

import ru.sdevo09.design_system.core.scheme.alias.DesignSchemeAlias
import ru.sdevo09.design_system.core.scheme.impl.component.other.DefaultShape
import ru.sdevo09.design_system.core.scheme.impl.component.other.DefaultSpacing
import ru.sdevo09.design_system.core.scheme.impl.component.other.DefaultStroke
import ru.sdevo09.design_system.core.scheme.impl.scheme.DefaultTypography
import ru.sdevo09.design_system.core.scheme.impl.scheme.color.DarkColorScheme

object DarkDesignScheme : DesignSchemeAlias{
    override val color = DarkColorScheme
    override val shape = DefaultShape
    override val spacing = DefaultSpacing
    override val stroke = DefaultStroke
    override val typography = DefaultTypography
}