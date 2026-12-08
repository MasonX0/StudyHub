package ru.sdevo09.design_system.component.atom.pill

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

import androidx.compose.runtime.getValue
import ru.sdevo09.design_system.component.state.InteractionState

data class PillState(
    val label: String,
    val size: PillSize = PillSize.Small,
    val interaction: InteractionState = InteractionState.Default,
    val squared: Boolean = false,
)

enum class PillSize { Small, Medium }

enum class PillIntent { Click }

internal data class PillDisplayState(
    val label: String,
    val enabled: Boolean,
    val selected: Boolean,
    val background: Color,
    val foreground: Color,
    val stroke: Color?,
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val typography: TextStyle,
)
