// Назначение: Модель состояния ProfileShortcutModel для профиля.
package ru.sdevo09.profile.presentation.screen.overview.model

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color

internal data class ProfileShortcutState(val title: String, val enabled: Boolean = true, val quick: Boolean = false, val icon: Int? = null)

internal data class ProfileShortcutDisplay(val background: Color, val foreground: Color)
