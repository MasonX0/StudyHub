package ru.sdevo09.design_system.component.atom.noteMiniRow

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.domain.model.Note
import ru.sdevo09.domain.model.Priority

data class NoteMiniRowState(
    val title: String,
    val tagSide: String,
    val type: Priority
)

fun Note.toMiniRowState(): NoteMiniRowState {
    return NoteMiniRowState(
        title = this.description,
        tagSide = this.emoji + " " + this.title,
        type = this.noteType
    )
}

data class NoteMiniRowColors(
    val backgroundColor: Color,
    val textColor: Color
)
@Composable
internal fun getNoteColors(state: NoteMiniRowState): NoteMiniRowColors {
    val colors = AshinaTheme.colorScheme
    val backgroundColor = when (state.type) {
        Priority.HARD -> colors.other.noteHighBackground
        Priority.MEDIUM -> colors.other.noteMediumBackground
        Priority.LOW -> colors.other.noteLowBackground
    }
    val textColor = when (state.type) {
        Priority.HARD -> colors.other.noteHigh
        Priority.MEDIUM -> colors.other.noteMedium
        Priority.LOW -> colors.other.noteLow
    }
    return NoteMiniRowColors(backgroundColor = backgroundColor, textColor = textColor)
}
