package ru.sdevo09.design_system.component.atom.prioritychip

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.domain.model.Priority


data class PriorityChipState(
    val text :String,
    val emoji : String,
    val priority: Priority
)

data class PriorityChipColors(
    val backgroundColor: Color,
    val textColor: Color
)
@Composable
internal fun getColors(state: PriorityChipState): PriorityChipColors {
    val colors = AshinaTheme.colorScheme
    val backgroundColor= when (state.priority){
        Priority.HARD -> colors.other.noteHighBackground
        Priority.MEDIUM ->colors.other.noteMediumBackground
        Priority.LOW -> colors.other.noteLowBackground
    }
    val textColor= when (state.priority){
        Priority.HARD -> colors.other.noteHigh
        Priority.MEDIUM ->colors.other.noteMedium
        Priority.LOW -> colors.other.noteLow
    }
    return PriorityChipColors(backgroundColor,textColor)
}
