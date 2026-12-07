// Назначение: Компонент интерфейса LessonNoteDivider для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.components.lessonnotedivider

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
internal fun LessonNoteDivider(
    color: Color,
    modifier: Modifier = Modifier,
    isOutlineOnly: Boolean = false,
) {

    val shape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .width(4.dp)
            .fillMaxHeight()
            .padding(vertical = 4.dp)
            .then(
                if (isOutlineOnly) {
                    Modifier.border(1.dp, color, shape)
                } else {
                    Modifier
                        .background(color, shape)
                        .border(1.dp, color, shape)
                }
            )
    )
}
