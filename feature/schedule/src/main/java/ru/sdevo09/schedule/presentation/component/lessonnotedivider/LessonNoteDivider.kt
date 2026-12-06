package ru.sdevo09.schedule.presentation.component.lessonnotedivider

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
    isOutlineOnly: Boolean = false, // Если true — только рамка, без заливки
) {
    // Форма капсулы (на макете Corner radius: 999)
    val shape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .width(4.dp) // Толщина девайдера по макету (52x6)
            .fillMaxHeight()
            .padding(vertical = 4.dp) // Небольшой отступ, чтобы не прилипал к краям
            .then(
                if (isOutlineOnly) {
                    Modifier.border(1.dp, color, shape)
                } else {
                    Modifier
                        .background(color, shape)
                        .border(1.dp, color, shape) // Обводка в цвет заливки (как на макете)
                }
            )
    )
}