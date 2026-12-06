package ru.sdevo09.studyhub.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarAppearance
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarDestination
import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarState
import ru.sdevo09.studyhub.navigation.routes.ChatsRoute
import ru.sdevo09.studyhub.navigation.routes.ProfileRoute
import ru.sdevo09.studyhub.navigation.routes.ScheduleRoute

internal fun NavDestination?.toBottomBarState(scheduleAppearance: BottomBarAppearance): BottomBarState? = when {
    this == null || hasRoute<ScheduleRoute>() -> BottomBarState(BottomBarDestination.Schedule, scheduleAppearance)
    hasRoute<ChatsRoute>() -> BottomBarState(BottomBarDestination.Chats, scheduleAppearance)
    hasRoute<ProfileRoute>() -> BottomBarState(BottomBarDestination.Profile, scheduleAppearance)
    else -> null
}
