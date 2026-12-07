package ru.sdevo09.schedule.presentation.component.schedulecontent

import ru.sdevo09.schedule.presentation.component.lessoncard.LessonCard
import ru.sdevo09.schedule.presentation.component.lessoncard.LessonCardIntent
import ru.sdevo09.schedule.presentation.component.lessoncard.toLessonAppearance
import androidx.compose.ui.res.stringResource
import ru.sdevo09.design_system.R as StudyLocale

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.sdevo09.design_system.AshinaTheme
import ru.sdevo09.design_system.component.atom.button.PrimaryButton
import ru.sdevo09.design_system.component.atom.button.PrimaryButtonState
import ru.sdevo09.schedule.presentation.component.fields.dayheading.DayHeading
import ru.sdevo09.schedule.presentation.component.fields.schedulegroupheader.ScheduleGroupHeader
import ru.sdevo09.schedule.presentation.component.fields.weekbadge.WeekBadge
import ru.sdevo09.schedule.presentation.viewmodel.ScheduleIntent

@Composable
internal fun ScheduleContent(
    state: ScheduleDisplayState,
    onIntent: (ScheduleIntent) -> Unit,
    modifier: Modifier = Modifier,
    hasChanges: Boolean = false,
    allowDemoLesson: Boolean = false,
) {
    val shapes = AshinaTheme.shape
    val themeStroke = AshinaTheme.stroke
    val spacing = AshinaTheme.spacing
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(start = spacing.s500, top = spacing.s500, end = spacing.s500, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(spacing.s300),
    ) {
        item {
            ScheduleGroupHeader(
                state.title,
                showChanges = hasChanges,
                onChanges = { onIntent(ScheduleIntent.Tools.ShowChanges) },
                onDemoLesson = { onIntent(ScheduleIntent.Calendar.CycleDemoActiveLesson) }.takeIf { allowDemoLesson },
            )
            state.week?.let { WeekBadge(it) }
            if (state.showOwnGroup) {
                PrimaryButton(
                    PrimaryButtonState(stringResource(StudyLocale.string.studyhub_ui_own_group)),
                    onIntent = { onIntent(ScheduleIntent.Tools.OpenOwnGroup) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = spacing.s300),
                )
            }

        }
        state.emptyMessage?.let { message ->
            item {
                if (state.findGroup == null) {
                    Column(Modifier.fillMaxWidth().fillParentMaxHeight(0.5f),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        androidx.compose.foundation.Image(
                            androidx.compose.ui.res.painterResource(ru.sdevo09.schedule.R.drawable.mockcat),
                            contentDescription = null, modifier = Modifier.weight(1f).fillMaxWidth())
                        Text(message)
                    }
                } else Text(message)
            }
        }
        items(state.days, key = { it.date.toEpochDay() }) { day ->
            val colors = AshinaTheme.colorScheme
            Column(
                Modifier.fillMaxWidth().border(themeStroke.small,
                    day.lessons.firstOrNull { it.isActive }?.type?.toLessonAppearance(colors)?.accent
                        ?: colors.other.borderDefault,
                    RoundedCornerShape(shapes.high)).padding(spacing.s300),
                verticalArrangement = Arrangement.spacedBy(spacing.s200),
            ) {
                DayHeading(day.heading, day.count)
                day.lessons.forEach { lesson ->
                    LessonCard(lesson, onIntent = { intent ->
                        when (intent) {
                            is LessonCardIntent.CheckIn -> onIntent(ScheduleIntent.Lesson.CheckInDemo(intent.lessonId))
                            is LessonCardIntent.Open -> onIntent(ScheduleIntent.Lesson.OpenLesson(intent.lessonId))
                        }
                    })
                }
            }
        }
    }
}
