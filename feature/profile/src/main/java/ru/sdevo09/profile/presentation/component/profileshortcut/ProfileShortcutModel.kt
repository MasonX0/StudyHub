package ru.sdevo09.profile.presentation.component.profileshortcut

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color

import androidx.compose.foundation.layout.*

internal data class ProfileShortcutState(val title: String, val enabled: Boolean = true, val quick: Boolean = false, val icon: Int? = null)

internal data class ProfileShortcutDisplay(val background: Color, val foreground: Color)
