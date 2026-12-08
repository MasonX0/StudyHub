// Назначение: Компонент интерфейса ScheduleGroupHeader для расписания.
package ru.sdevo09.schedule.presentation.shared.components.fields.schedulegroupheader
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale
import androidx.compose.ui.tooling.preview.Preview

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import ru.sdevo09.schedule.R as FeatureStrings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIcon
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconState
import ru.sdevo09.design_system.component.atom.iconbutton.ActionIconStyle

@Composable
internal fun ScheduleGroupHeader(
    title: String,
    modifier: Modifier = Modifier,
    showChanges: Boolean = false,
    onChanges: () -> Unit = {},
    onDemoLesson: (() -> Unit)? = null,
) {
    val colors = AshinaTheme.colorScheme
    val themeSpacing = AshinaTheme.spacing
    val themeTypography = AshinaTheme.typography
    Row(modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = themeSpacing.s150),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), style = themeTypography.headline.emphasized, color = colors.text.primary)
        if (showChanges) {
            Box(Modifier.size(44.dp).clickable(role = Role.Button, onClick = onChanges),
                contentAlignment = Alignment.Center) {
                Image(
                    painterResource(StudyLocale.drawable.ic_studyhub_warning_triangle),
                    contentDescription = stringResource(FeatureStrings.string.schedule_changes_title),
                    modifier = Modifier.size(24.dp),
                    colorFilter = ColorFilter.tint(colors.other.noteHigh),
                )
            }
        }
        onDemoLesson?.let { cycle ->
            ActionIcon(ActionIconState(StudyLocale.drawable.ic_studyhub_check,
                stringResource(FeatureStrings.string.schedule_demo_active_lesson), ActionIconStyle.Success),
                onIntent = { cycle() })
        }
    }
}

@Preview(showBackground = true, widthDp = 350)
@Composable
private fun ScheduleGroupHeaderPreview() {
    AshinaTheme(isDarkTheme = false) {
        ScheduleGroupHeader(stringResource(StudyLocale.string.studyhub_ui_preview_group))
    }
}
