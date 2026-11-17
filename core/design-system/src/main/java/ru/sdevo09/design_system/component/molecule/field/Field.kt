package ru.sdevo09.design_system.component.molecule.menurow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import ru.sdevo09.design_system.component.atom.iconbutton.IconButton
import ru.sdevo09.design_system.R

@Composable
fun Field(
    state: FieldState,
    modifier: Modifier = Modifier,
    onClick:()->Unit={}
){
    val colors = AshinaTheme.colorScheme
    val shape = AshinaTheme.shape
    val typography = AshinaTheme.typography
    val spacing = AshinaTheme.spacing
    val stroke = AshinaTheme.stroke
    val fieldColors = getColors(state)

        Column(
            modifier= modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(shape.medium))
                .background(colors.background.secondary)
                .border(stroke.small,
                    fieldColors.strokeColor,
                    RoundedCornerShape(shape.medium))
                .clickable(onClick=onClick)
                .padding(spacing.s400),
            verticalArrangement = Arrangement.spacedBy(spacing.s100))
        {
            Text(
                text = state.text,
                style = typography.label.regular,
                color = fieldColors.textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Text(
                text = state.description,
                style = typography.body.emphasized, //todo
                color = colors.text.primary ,
            )
        }
}

@Preview(showBackground = true)
@Composable
fun FieldPreview() {
    AshinaTheme(
    ) {
        Column (modifier = Modifier.fillMaxWidth().padding(15.dp), verticalArrangement =Arrangement.spacedBy(30.dp)) {
            Field(mockMenuRowState[0])
            Field(mockMenuRowState[1])
            Field(mockMenuRowState[2])
             }
        }
}
data class FieldState(
    val text :String,
    val description :String,
    val fieldType : FieldType
)


enum class FieldType{
    DEFAULT,
    FOCUSED,
    ERROR
}
data class FieldColors(
    val strokeColor: Color,
    val textColor: Color

)
@Composable
private fun getColors(state: FieldState): FieldColors {
    val colors = AshinaTheme.colorScheme
    val strokeColor= when (state.fieldType){
        FieldType.DEFAULT -> colors.other.borderDefault
        FieldType.FOCUSED ->colors.other.borderFocus
        FieldType.ERROR ->colors.other.noteHigh }
    val textColor= if (state.fieldType == FieldType.ERROR) colors.other.noteHigh
    else colors.text.secondary
    return FieldColors(strokeColor,textColor)
}

private val mockMenuRowState = listOf(FieldState("Заголовок", "Подготовиться к практике", FieldType.DEFAULT),
    FieldState("Заголовок", "Подготовиться к практике", FieldType.FOCUSED),
    FieldState("Заголовок", "Подготовиться к практике", FieldType.ERROR))