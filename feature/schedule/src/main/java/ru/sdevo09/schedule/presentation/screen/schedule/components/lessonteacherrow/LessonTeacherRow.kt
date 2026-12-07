// Назначение: Компонент интерфейса LessonTeacherRow для расписания.
package ru.sdevo09.schedule.presentation.screen.schedule.components.lessonteacherrow

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.R as DesignR
import ru.sdevo09.design_system.R as StudyLocale
import ru.sdevo09.schedule.presentation.screen.schedule.model.LessonTeacherRowState
import ru.sdevo09.schedule.presentation.screen.schedule.utils.toDisplay

@Composable
internal fun LessonTeacherRow(state: LessonTeacherRowState, onIntent: (String) -> Unit, modifier: Modifier = Modifier) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val themeTypography = AshinaTheme.typography
    val display = state.toDisplay(LocalContext.current.resources)
    val colors = AshinaTheme.colorScheme
    val spacing = AshinaTheme.spacing
    val shape = RoundedCornerShape(shapes.medium)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.s100)) {
        Text(display.context, modifier = Modifier.align(Alignment.End),
            style = themeTypography.label.emphasized, color = colors.other.brandNavy)
        Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).clip(shape)
            .border(themeStroke.small, colors.other.surfacePressed, shape)
            .clickable(role = Role.Button) { onIntent(display.name) }
            .padding(start = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(display.name, modifier = Modifier.weight(1f), style = themeTypography.title.emphasized,
                color = colors.text.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(Modifier.size(44.dp).background(colors.background.tertiary, shape), contentAlignment = Alignment.Center) {
                Image(painterResource(DesignR.drawable.ic_studyhub_person), stringResource(StudyLocale.string.studyhub_common_open_teacher), Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(colors.icon.primary))
            }
        }
    }
}
