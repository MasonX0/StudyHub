package ru.sdevo09.design_system.component.atom.chip

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun Chip(
    state: ChipState,
    modifier: Modifier = Modifier,
    onClick: ()->Unit ={}
){
    val colors = AshinaTheme.colorScheme
    val shape = AshinaTheme.shape
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing


    Row(
        modifier = modifier
            .clickable(onClick = onClick)
            .clip(RoundedCornerShape(shape.full))
            .background(if (state.isSelected) colors.other.accentPrimary
            else colors.background.secondary)
            .padding(vertical = spacing.s200,
                horizontal = spacing.s400),
        verticalAlignment = Alignment.CenterVertically
    )
    {
       Text(
           text = state.text,
           style = typography.label.emphasized,
           color = if (state.isSelected) colors.other.accentOnAccent else colors.text.secondary ,
           maxLines = 1,
           overflow = TextOverflow.Ellipsis,
           modifier = Modifier.weight(1f, fill = false)
       )
    }
}

@Preview(showBackground = true)
@Composable
fun ChipPreview() {
    AshinaTheme(
    ) {
        Chip(mockChipState)}
}
data class ChipState(
    val text :String,
    val isSelected : Boolean = false
)

private val mockChipState = ChipState("Предметы")