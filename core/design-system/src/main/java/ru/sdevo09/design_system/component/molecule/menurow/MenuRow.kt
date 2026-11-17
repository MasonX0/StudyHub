package ru.sdevo09.design_system.component.molecule.menurow

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.chip.ChipState
import ru.sdevo09.design_system.component.atom.iconbutton.IconButton
import ru.sdevo09.design_system.R
import ru.sdevo09.design_system.component.atom.prioritychip.PriorityChipState

@Composable
fun MenuRow(
    state: MenuRowState,
    modifier: Modifier = Modifier,
    onIconButtonClick : ()->Unit = {},
    onRightArrowClick:()->Unit={}
){
    val colors = AshinaTheme.colorScheme
    val shape = AshinaTheme.shape
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing


    Row(
        modifier = modifier
            .clip(RoundedCornerShape(shape.high))
            .background(colors.background.secondary)
            .padding(spacing.s400),
        horizontalArrangement = Arrangement.spacedBy(spacing.s300),
        verticalAlignment = Alignment.CenterVertically
    )
    {
        IconButton(onClick = onIconButtonClick)
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.s100),
                modifier= Modifier.weight(1f))
        {
            Text(
                text = state.text,
                style = typography.body.emphasized,
                color = colors.text.primary ,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Text(
                text = state.text,
                style = typography.label.regular,
                color = colors.text.secondary ,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
        Icon(painterResource(R.drawable.i24_archive),
            null,
            tint = colors.icon.tertiary,
            modifier = Modifier.size(16.dp).clickable(onClick = onRightArrowClick))

    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun MenuRowPreview() {
    AshinaTheme(
    ) {
        MenuRow(mockMenuRowState)}
}
data class MenuRowState(
    val text :String,
    val description :String,
)



private val mockMenuRowState = MenuRowState("Учебные материалы", "Лекции, задания и файлы")