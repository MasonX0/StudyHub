package ru.sdevo09.design_system.core.scheme.alias.scheme

import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorBackgroundAlias
import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorIconAlias
import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorOtherAlias
import ru.sdevo09.design_system.core.scheme.alias.component.color.ColorTextAlias

interface ColorSchemeAlias {
    val background : ColorBackgroundAlias
    val icon : ColorIconAlias
    val text : ColorTextAlias
    val other: ColorOtherAlias
}