package ru.sdevo09.design_system.component.atom.iconbutton

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape

import androidx.annotation.DrawableRes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.component.state.InteractionState

data class ActionIconState(
    @DrawableRes val icon: Int,
    val description: String,
    val style: ActionIconStyle = ActionIconStyle.Surface,
    val interaction: InteractionState = InteractionState.Default,
    val glyphSize: Dp = 24.dp,
    val squared: Boolean = false,
)

enum class ActionIconStyle { Surface, Accent, Subtle, Success, Warning }

enum class ActionIconIntent { Click }

internal data class ActionIconDisplayState(
    val icon: Int,
    val description: String,
    val enabled: Boolean,
    val size: Dp,
    val shape: Shape,
    val background: Color,
    val border: Color?,
    val tint: Color,
)
