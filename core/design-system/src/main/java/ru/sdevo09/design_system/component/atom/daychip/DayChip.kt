package ru.sdevo09.design_system.component.atom.daychip

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme

@Composable
fun DayChip(
    state: DayChipState,
    modifier: Modifier = Modifier,
    onClick: ()->Unit ={}
){
    val colors = AshinaTheme.colorScheme
    val shape = AshinaTheme.shape
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val stroke = AshinaTheme.stroke


    Column (
        modifier = modifier
            .clip(RoundedCornerShape(shape.medium))
            .background(if (state.isSelected) colors.other.accentPrimary
            else colors.background.secondary)
            .border(stroke.small,
                colors.other.borderDefault,
                RoundedCornerShape(shape.medium))
            .clickable(onClick = onClick)
            .padding(vertical = spacing.s200,
                horizontal = spacing.s400),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.s100)
    )
    {
        Text(
            text = state.text,
            style = typography.label.regular,
            color = if (state.isSelected) colors.other.accentOnAccent else colors.text.secondary ,
        )
        Text(
            text = state.number,
            style = typography.body.emphasized,
            color = if (state.isSelected) colors.other.accentOnAccent else colors.text.primary ,
        )

    }
}

@Preview(showBackground = true)
@Composable
fun DayChipPreview() {
    AshinaTheme(
    ) {

        Row (modifier = Modifier.fillMaxWidth().padding(15.dp), horizontalArrangement =Arrangement.spacedBy(8.dp)) {
            DayChip(mockDayChipState[0])
            DayChip(mockDayChipState[1])
        }
    }
}

private val mockDayChipState = listOf(DayChipState("Пн","16",true),
    DayChipState("Вт","17"))