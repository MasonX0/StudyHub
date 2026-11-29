package ru.sdevo09.design_system.component.atom.prioritychip

import androidx.compose.runtime.Composable
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.domain.model.Priority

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
