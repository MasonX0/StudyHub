// Назначение: Компонент интерфейса LessonRoomBadge для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.components.fields.lessonroombadge
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import ru.sdevo09.design_system.AshinaTheme

@Composable
internal fun LessonRoomBadge(room: String, accent: Color, background: Color, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeSpacing = AshinaTheme.spacing
    val themeStroke = AshinaTheme.stroke
    val themeTypography = AshinaTheme.typography
    val shape = RoundedCornerShape(shapes.small)
    Text(
        text = room,
        style = themeTypography.label.emphasized,
        color = accent,
        modifier = modifier.background(background, shape)
            .border(themeStroke.small, accent, shape)
            .padding(horizontal = themeSpacing.s200, vertical = themeSpacing.s100),
    )
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun LessonRoomBadgePreview() {
    AshinaTheme(isDarkTheme = false) {
        val colors = AshinaTheme.colorScheme
        LessonRoomBadge("1-333", colors.other.accentPrimary, colors.other.accentSubtle)
    }
}
