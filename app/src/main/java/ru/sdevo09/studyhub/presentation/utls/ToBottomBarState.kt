package ru.sdevo09.studyhub.presentation.utls

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import ru.sdevo09.design_system.component.organism.navigation.BottomBarAppearance
import ru.sdevo09.design_system.component.organism.navigation.BottomBarDestination
import ru.sdevo09.design_system.component.organism.navigation.BottomBarState
import ru.sdevo09.studyhub.navigation.rout.ChatsRoute
import ru.sdevo09.studyhub.navigation.rout.LearningRoute
import ru.sdevo09.studyhub.navigation.rout.ScheduleRoute

internal fun NavDestination?.toBottomBarState(scheduleAppearance: BottomBarAppearance): BottomBarState? = when {
    this == null || hasRoute<ScheduleRoute>() -> BottomBarState(BottomBarDestination.Schedule, scheduleAppearance)
    hasRoute<ChatsRoute>() -> BottomBarState(BottomBarDestination.Chats, scheduleAppearance)
    hasRoute<LearningRoute>() -> BottomBarState(BottomBarDestination.Learning, scheduleAppearance)
    else -> null
}
