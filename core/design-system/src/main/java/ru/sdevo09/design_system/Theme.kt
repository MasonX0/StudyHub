package ru.sdevo09.design_system

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import ru.sdevo09.design_system.core.scheme.alias.DesignSchemeAlias
import ru.sdevo09.design_system.core.scheme.alias.component.other.ShapeAlias
import ru.sdevo09.design_system.core.scheme.alias.component.other.SpacingAlias
import ru.sdevo09.design_system.core.scheme.alias.component.other.StrokeAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias
import ru.sdevo09.design_system.core.scheme.alias.scheme.TypographyAlias
import ru.sdevo09.design_system.core.scheme.impl.DarkDesignScheme
import ru.sdevo09.design_system.core.scheme.impl.LightDesignScheme

internal val LocalDesignScheme = staticCompositionLocalOf<DesignSchemeAlias> {
    error("No DesignScheme provided.")
}

@Composable
fun AshinaTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    content : @Composable () ->Unit
){
    var designScheme = if (isDarkTheme) DarkDesignScheme else LightDesignScheme

    CompositionLocalProvider(
        LocalDesignScheme provides designScheme
    ) {
        content()
    }
}
object AshinaTheme {
    val colorScheme: ColorSchemeAlias
        @Composable get() = LocalDesignScheme.current.color
    val typography : TypographyAlias
        @Composable get() = LocalDesignScheme.current.typography
    val spacing: SpacingAlias
        @Composable get() = LocalDesignScheme.current.spacing
    val shape: ShapeAlias
        @Composable get() = LocalDesignScheme.current.shape
    val stroke: StrokeAlias
        @Composable get() = LocalDesignScheme.current.stroke
}
