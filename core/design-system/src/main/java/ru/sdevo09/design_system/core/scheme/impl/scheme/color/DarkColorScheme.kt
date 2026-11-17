package ru.sdevo09.design_system.core.scheme.impl.scheme.color

import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.design_system.core.scheme.impl.component.color.dark.DarkColorBackground
import ru.sdevo09.design_system.core.scheme.impl.component.color.dark.DarkColorIcon
import ru.sdevo09.design_system.core.scheme.impl.component.color.dark.DarkColorOther
import ru.sdevo09.design_system.core.scheme.impl.component.color.dark.DarkColorText

object DarkColorScheme: ColorSchemeAlias {
    override val background = DarkColorBackground
    override val icon = DarkColorIcon
    override val text = DarkColorText
    override val other = DarkColorOther
}