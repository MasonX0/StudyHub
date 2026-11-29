package ru.sdevo09.design_system.component.atom.pill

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
