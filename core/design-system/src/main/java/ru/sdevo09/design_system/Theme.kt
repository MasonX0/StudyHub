package ru.sdevo09.design_system

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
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
    val designScheme = if (isDarkTheme) DarkDesignScheme else LightDesignScheme
    val ashina = designScheme.color
    val base = if (isDarkTheme) darkColorScheme() else lightColorScheme()
    val material = base.copy(
        primary = ashina.other.accentPrimary,
        onPrimary = ashina.other.accentOnAccent,
        primaryContainer = ashina.other.accentSubtle,
        onPrimaryContainer = ashina.text.primary,
        secondaryContainer = ashina.background.tertiary,
        onSecondaryContainer = ashina.text.primary,
        background = ashina.background.primary,
        onBackground = ashina.text.primary,
        surface = ashina.background.secondary,
        onSurface = ashina.text.primary,
        surfaceVariant = ashina.background.tertiary,
        onSurfaceVariant = ashina.text.secondary,
        outline = ashina.text.tertiary,
        outlineVariant = ashina.other.borderDefault,
        error = ashina.other.noteHigh,
        errorContainer = ashina.other.noteHighBackground,
    )

    CompositionLocalProvider(
        LocalDesignScheme provides designScheme
    ) {
        MaterialTheme(colorScheme = material, content = content)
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
