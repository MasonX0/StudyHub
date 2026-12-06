package ru.sdevo09.notes.presentation.component.heading

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun Heading(value: String) = run {
    val colors = AshinaTheme.colorScheme
    val themeTypography = AshinaTheme.typography
    Text(value, style = themeTypography.headline.emphasized,
    color = colors.text.primary)
}
