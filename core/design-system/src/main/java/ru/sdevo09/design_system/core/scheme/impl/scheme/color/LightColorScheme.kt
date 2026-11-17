package ru.sdevo09.design_system.core.scheme.impl.scheme.color

import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.design_system.core.scheme.impl.component.color.light.LightColorBackground
import ru.sdevo09.design_system.core.scheme.impl.component.color.light.LightColorIcon
import ru.sdevo09.design_system.core.scheme.impl.component.color.light.LightColorOther
import ru.sdevo09.design_system.core.scheme.impl.component.color.light.LightColorText

object LightColorScheme: ColorSchemeAlias {
    override val background = LightColorBackground
    override val icon = LightColorIcon
    override val text = LightColorText
    override val other = LightColorOther
}