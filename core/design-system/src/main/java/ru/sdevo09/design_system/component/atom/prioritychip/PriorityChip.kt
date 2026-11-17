package ru.sdevo09.design_system.component.atom.prioritychip

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun PriorityChip(
    state: PriorityChipState,
    modifier: Modifier = Modifier,
    onClick: ()->Unit ={}
){
    val shape = AshinaTheme.shape
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val priorityChipColors = getColors(state)

    Row(
        modifier = modifier
            .clickable(onClick = onClick)
            .clip(RoundedCornerShape(shape.small))
            .background(priorityChipColors.backgroundColor)
            .padding(vertical = spacing.s100,
                horizontal = spacing.s200),
        horizontalArrangement = Arrangement.spacedBy(spacing.s100),
        verticalAlignment = Alignment.CenterVertically
    )
    {
        Text(
            text = state.emoji,
            style = typography.label.emphasized,
        )
        Text(
            text = state.text,
            style = typography.label.emphasized,
            color = priorityChipColors.textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PriorityChipPreview() {
    AshinaTheme(
    ) {
        Row( horizontalArrangement = Arrangement.spacedBy(30.dp),
            verticalAlignment = Alignment.CenterVertically ) {
            PriorityChip(mockPriorityChipStates[0])
            PriorityChip(mockPriorityChipStates[1])
            PriorityChip(mockPriorityChipStates[2])
        }
    }
}







data class PriorityChipState(
    val text :String,
    val emoji : String,
    val priority: Priority
)
enum class Priority{
    HARD,
    MEDIUM,
    LOW
}
data class PriorityChipColors(
    val backgroundColor: Color,
    val textColor: Color
)
@Composable
private fun getColors(state: PriorityChipState): PriorityChipColors {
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

private val mockPriorityChipStates = listOf(PriorityChipState("Важно","\uD83E\uDD29",
    Priority.HARD), PriorityChipState("Напоминаю","\uD83E\uDD1D",
    Priority.MEDIUM),PriorityChipState("Подготовиться к кр","\uD83D\uDE0E",
    Priority.LOW))