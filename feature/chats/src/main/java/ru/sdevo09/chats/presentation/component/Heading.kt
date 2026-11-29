package ru.sdevo09.chats.presentation.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun Heading(title: String) {
    val colors = AshinaTheme.colorScheme
    val themeTypography = AshinaTheme.typography
    Text(title, style = themeTypography.headline.emphasized, color = colors.text.primary)
}
