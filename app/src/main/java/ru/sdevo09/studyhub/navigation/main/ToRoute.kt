package ru.sdevo09.studyhub.navigation.main

import ru.sdevo09.design_system.component.organism.navigation.bottombar.BottomBarDestination
import ru.sdevo09.studyhub.navigation.routes.ChatsRoute
import ru.sdevo09.studyhub.navigation.routes.ProfileRoute
import ru.sdevo09.studyhub.navigation.routes.ScheduleRoute

internal fun BottomBarDestination.toRoute(): Any = when (this) {
    BottomBarDestination.Profile -> ProfileRoute
    BottomBarDestination.Schedule -> ScheduleRoute
    BottomBarDestination.Chats -> ChatsRoute
}
