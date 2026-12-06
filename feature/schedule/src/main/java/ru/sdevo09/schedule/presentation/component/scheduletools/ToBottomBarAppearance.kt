package ru.sdevo09.schedule.presentation.component.scheduletools

import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarAppearance
import ru.sdevo09.schedule.presentation.model.LessonType
import ru.sdevo09.schedule.presentation.model.ScheduleItemState

fun ScheduleItemState.toBottomBarAppearance(): BottomBarAppearance {
    val content = this as? ScheduleItemState.ScheduleContent ?: return BottomBarAppearance.Idle
    val lesson = content.schedule.firstOrNull { it.id == content.activeLessonId } ?: return BottomBarAppearance.Idle
    return when (LessonType.fromLabel(lesson.type)) {
        LessonType.Lecture -> BottomBarAppearance.Lecture
        LessonType.Practice -> BottomBarAppearance.Practice
        LessonType.Lab -> BottomBarAppearance.Lab
        LessonType.Conference -> BottomBarAppearance.Conference
    }
}
