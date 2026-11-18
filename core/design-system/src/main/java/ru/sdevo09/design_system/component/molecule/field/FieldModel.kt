package ru.sdevo09.design_system.component.molecule.field

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.AshinaTheme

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
internal fun getColors(state: FieldState): FieldColors {
    val colors = AshinaTheme.colorScheme
    val strokeColor= when (state.fieldType){
        FieldType.DEFAULT -> colors.other.borderDefault
        FieldType.FOCUSED ->colors.other.borderFocus
        FieldType.ERROR ->colors.other.noteHigh }
    val textColor= if (state.fieldType == FieldType.ERROR) colors.other.noteHigh
    else colors.text.secondary
    return FieldColors(strokeColor,textColor)
}
