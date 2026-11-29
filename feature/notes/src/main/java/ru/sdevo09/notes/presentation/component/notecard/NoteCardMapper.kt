package ru.sdevo09.notes.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.core.scheme.alias.scheme.ColorSchemeAlias

internal data class NoteCardDisplay(val fill: Color, val border: Color, val minHeight: Dp, val previewLines: Int)

internal fun NoteCardState.toDisplay(colors: ColorSchemeAlias): NoteCardDisplay = when {
    pinned -> NoteCardDisplay(colors.other.noteLowBackground, colors.other.dateOutline, 66.dp, 1)
    date?.contains('\n') == true -> NoteCardDisplay(colors.background.primary, colors.other.surfacePressed, 78.dp, 2)
    else -> NoteCardDisplay(colors.background.primary, colors.other.accentTint, 78.dp, 2)
}
